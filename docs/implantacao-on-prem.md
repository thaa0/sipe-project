# Guia de implantação do SIPE (on-premise, um campus)

Este guia sobe uma instância do **SIPE — Sistema de Inspeção Preventiva de Extintores** num servidor Linux do campus,
do zero até o primeiro acesso do Administrador. Não é preciso conhecer o código: só Docker e um terminal.

> Cada campus tem a **sua própria instância** (servidor e banco independentes), com o mesmo código. Não há
> instância compartilhada entre campi.

## 1. Como fica no servidor

```
celular / navegador ──HTTPS 443──► Nginx ──► frontend (Next.js) ──► API (Spring Boot) ──► PostgreSQL
                       (HTTP 80 redireciona)                                    └──► SMTP institucional
```

| Serviço | Imagem / build | Exposto na rede? | Observação |
|---|---|---|---|
| `nginx` | `nginx:1.27-alpine` | **sim** (80 e 443) | HTTPS com o certificado do campus |
| `frontend` | build de `frontend/` | não | PWA e BFF (sessão em cookies seguros) |
| `api` | build de `backend/sipe/` | não | perfil `prod`; aplica as migrations do banco ao iniciar |
| `postgres` | `postgres:16-alpine` | não | dados no volume `<SIPE_INSTANCIA>_banco` |

Tudo é open source e sem custo de licença.

## 2. Pré-requisitos

- **Servidor Linux** (ex.: Ubuntu Server 22.04/24.04 ou Debian 12) com no mínimo **2 vCPU, 4 GB de RAM e 20 GB de disco**.
- **Docker Engine 24+** com o plugin **Docker Compose v2** (`docker compose version` deve responder).
  Instalação: <https://docs.docker.com/engine/install/>.
- **git** (`sudo apt install git`).
- **Domínio** apontando para o servidor (ex.: `sipe.campus.ifba.edu.br`), combinado com a TI.
- **Certificado HTTPS** desse domínio (arquivos `.pem`), fornecido pela TI do IFBA. HTTPS é **obrigatório**: sem ele o
  navegador do celular bloqueia a câmera (leitura do QR) e o modo offline.
- **Conta SMTP institucional** (servidor, porta, usuário, senha e endereço remetente) para os e-mails de alerta.
- Portas **80 e 443** liberadas no firewall do servidor.

## 3. Passo a passo

### 3.1 Baixar o código

```bash
sudo mkdir -p /opt/sipe && sudo chown "$USER" /opt/sipe
git clone <url-do-repositório> /opt/sipe
cd /opt/sipe
```

> Para uma versão específica: `git checkout <tag-ou-branch>`.

### 3.2 Configurar as variáveis

```bash
cp .env.example .env
chmod 600 .env          # o .env guarda senhas: só o dono lê
nano .env
```

Preencha pelo menos:

| Variável | O que é | Como obter |
|---|---|---|
| `COMPOSE_FILE` | descomente com `docker-compose.prod.yml` | — |
| `SIPE_INSTANCIA` | nome curto da instância (ex.: `sipe-salvador`) | escolha |
| `SIPE_DOMINIO` | domínio público (o do certificado) | TI |
| `DB_PASSWORD` | senha do banco | `openssl rand -base64 24` |
| `JWT_SECRET` | segredo dos tokens (≥ 32 bytes) | `openssl rand -base64 48` |
| `SIPE_ADMIN_NOME`, `SIPE_ADMIN_EMAIL`, `SIPE_ADMIN_SENHA` | primeiro Administrador | defina |
| `SIPE_FREQUENCIA_INSPECAO_DIAS`, `SIPE_DIAS_ANTECEDENCIA_ALERTA` | intervalo de inspeção e antecedência dos alertas (dias) | norma do campus |
| `SMTP_HOST`, `SMTP_PORT`, `SMTP_USER`, `SMTP_PASSWORD`, `SMTP_REMETENTE` | e-mail institucional | TI |

As demais têm padrão e estão comentadas no próprio `.env.example` (fuso, horário da rotina diária, validade da
sessão, STARTTLS...). Linhas marcadas como `[dev]` não são usadas em produção.

> Se faltar uma variável obrigatória, o `docker compose` recusa subir e diz qual é. Se mesmo assim a API iniciar
> sem alguma (ex.: valor em branco), ela para com o relatório "A API não pode iniciar em produção sem estas
> variáveis de ambiente", listando-as.

### 3.3 Instalar o certificado (HTTPS)

Copie os arquivos para `deploy/certs/` com estes nomes:

```bash
cp /caminho/do/certificado-com-cadeia.pem deploy/certs/fullchain.pem   # certificado + cadeia intermediária
cp /caminho/da/chave-privada.pem          deploy/certs/privkey.pem
chmod 600 deploy/certs/privkey.pem
```

- `fullchain.pem` deve ter **o certificado do domínio primeiro** e depois os intermediários (se a TI entregar em
  arquivos separados: `cat dominio.crt intermediario.crt > deploy/certs/fullchain.pem`).
- Os `.pem` não vão para o git (`.gitignore`).

### 3.4 Subir

```bash
docker compose up -d --build
```

A primeira vez demora alguns minutos (compila a API e o frontend no próprio servidor). Acompanhe:

```bash
docker compose ps            # todos devem ficar "healthy" (o nginx fica "Up")
docker compose logs -f api   # Ctrl+C para sair
```

Na primeira subida a API cria as tabelas, o **Administrador inicial** e a **configuração do campus** (com as
variáveis `SIPE_ADMIN_*`, `SIPE_FREQUENCIA_INSPECAO_DIAS` e `SIPE_DIAS_ANTECEDENCIA_ALERTA`). Nas próximas subidas
essas variáveis são ignoradas.

### 3.5 Primeiro acesso

1. Abra `https://<SIPE_DOMINIO>` e entre com `SIPE_ADMIN_EMAIL` / `SIPE_ADMIN_SENHA`.
2. Em **Configurações**, toque em **Enviar e-mail de teste** (seção 4).
3. Em **Planta**, envie a imagem da planta baixa do campus.
4. Em **Gestores**, cadastre os Gestores. Eles cadastram os Inspetores e os extintores.

## 4. Testar o e-mail (SMTP)

Como Admin, em **Configurações → E-mail da instância → Enviar e-mail de teste**. O SIPE manda uma mensagem
"[SIPE] E-mail de teste" para o e-mail do Admin.

- **Chegou:** os alertas de vencimento, avisos de ocorrência e de inspeção não registrada vão funcionar.
- **Erro na tela:** a mensagem traz o motivo dado pelo servidor de e-mail. Causas comuns:

| Sintoma | Verifique |
|---|---|
| "Connection refused" / "timed out" | `SMTP_HOST`, `SMTP_PORT` e se o firewall libera a saída do servidor para o SMTP |
| "Authentication failed" | `SMTP_USER`, `SMTP_PASSWORD`, `SMTP_AUTH=true` |
| "STARTTLS is required" | `SMTP_STARTTLS=true` (porta 587) |
| Envio ok mas não chega | spam; se o `SMTP_REMETENTE` é aceito pelo servidor institucional |

Depois de alterar o `.env`: `docker compose up -d` (recria só o que mudou).

## 5. Conferência final (no celular)

- [ ] `http://<domínio>` redireciona para `https://` e o cadeado aparece sem alerta.
- [ ] Login do Admin, de um Gestor e de um Inspetor.
- [ ] Inspetor: **Escanear** abre a câmera e lê a etiqueta QR (gerada em Extintores → Etiquetas).
- [ ] Instalar o app: no Android (Chrome) menu ⋮ → **Instalar app**; no iPhone (Safari) Compartilhar →
      **Adicionar à Tela de Início**.
- [ ] Offline: com o app aberto online uma vez na tela Escanear, ative o **modo avião**, abra o app, faça uma
      inspeção ("salva neste aparelho"), desative o modo avião e confira o envio automático em
      **Pendentes de sincronização**.
- [ ] E-mail de teste recebido (seção 4).
- [ ] A rotina diária de alertas roda às 07:00 (horário do campus); ajuste com `SIPE_ALERTAS_CRON` se quiser.

## 6. Atualizar para uma nova versão

```bash
cd /opt/sipe
docker compose exec -T postgres pg_dump -U "$(grep ^DB_USER= .env | cut -d= -f2)" -Fc sipe > backup-antes-de-atualizar.dump
git pull                     # ou: git fetch && git checkout <nova-tag>
docker compose up -d --build
docker compose ps
```

As mudanças no banco (migrations Flyway) são aplicadas sozinhas quando a API inicia. Os dados ficam no volume e não
se perdem ao recriar os containers.

> **Nunca** use `docker compose down -v`: o `-v` apaga o volume do banco.

## 7. Nova instância para outro campus

Recomendado: **um servidor por campus**, repetindo este guia com o `.env` daquele campus (`SIPE_INSTANCIA`,
`SIPE_DOMINIO`, certificado, Admin e SMTP próprios). Cada instância tem banco e dados independentes.

No **mesmo servidor** também é possível, em outra pasta (ex.: `/opt/sipe-outro-campus`) com outro `SIPE_INSTANCIA`
(containers e volume separados). Como só um processo usa as portas 80/443, a segunda instância precisa de outras
portas (`HTTP_PORT`/`HTTPS_PORT`) ou de outro IP no servidor — combine com a TI.

## 8. Backup (manual)

Backup automatizado não faz parte do MVP. Para uma cópia manual:

```bash
# gerar
docker compose exec -T postgres pg_dump -U sipe -Fc sipe > sipe-$(date +%F).dump
# restaurar (instância parada só a API e o frontend)
docker compose stop api frontend
docker compose exec -T postgres pg_restore -U sipe -d sipe --clean --if-exists < sipe-AAAA-MM-DD.dump
docker compose start api frontend
```

Guarde as cópias fora do servidor. Use o `DB_USER`/`DB_NAME` do seu `.env` se forem diferentes de `sipe`.

## 9. Solução de problemas

| Sintoma | O que fazer |
|---|---|
| `docker compose` diz "required variable ... is missing a value" | preencha a variável indicada no `.env` |
| API reinicia sem parar | `docker compose logs api`: o relatório no fim diz o motivo (variável ausente, carga inicial, banco) |
| "A carga inicial da instância não pôde ser executada" | faltam `SIPE_ADMIN_*` ou os dias de inspeção/alerta na primeira subida |
| Nginx não sobe (`cannot load certificate`) | nomes/caminho em `deploy/certs/`, ordem do `fullchain.pem` |
| Página 502 Bad Gateway | API ou frontend ainda iniciando ou com erro: `docker compose ps` e `logs` |
| Login volta sempre para a tela de login | acesso por `http://` ou IP: use `https://<SIPE_DOMINIO>` (cookies exigem HTTPS) |
| Câmera não abre no celular | precisa de HTTPS válido; conceda a permissão de câmera ao site |
| Horários errados nos e-mails | `SIPE_FUSO_HORARIO` (padrão `America/Bahia`) |

Comandos úteis: `docker compose ps`, `docker compose logs -f <serviço>`, `docker compose restart <serviço>`,
`docker compose down` (para tudo **sem** apagar dados).

## 10. Referência

- Variáveis: `.env.example` (todas comentadas).
- Serviços e portas: `docker-compose.prod.yml`.
- Nginx: `deploy/nginx/sipe.conf.template`.
- Verificação de saúde da API (interna): `GET /api/v1/saude`.
