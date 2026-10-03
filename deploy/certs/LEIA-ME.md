# Certificados do HTTPS

Coloque aqui os arquivos do certificado do campus (fornecidos pela TI do IFBA), com estes nomes:

- `fullchain.pem` — certificado do domínio seguido da cadeia intermediária;
- `privkey.pem` — chave privada (permissão de leitura só para root: `chmod 600 privkey.pem`).

Esta pasta é montada só para leitura no Nginx (`docker-compose.prod.yml`). Os arquivos `.pem` não vão para o git.
Veja `docs/implantacao-on-prem.md`, seção "HTTPS".
