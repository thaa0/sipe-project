import Link from "next/link";
import type { ComponentType } from "react";

import { IconeAbrir, IconeEnviarPendentes, ICONES_ROTA, IconeSemInternet } from "@/componentes/Icones";
import { rotasDoPerfil, type Perfil } from "@/lib/permissoes";
import { obterUsuarioLogado } from "@/lib/servidor/usuario-logado";

import estilos from "./inicio.module.css";

type Atalho = { caminho: string; rotulo: string; descricao: string; Icone: ComponentType<{ weight?: "fill" }> };

const DESCRICOES: Record<string, string> = {
  "/inspecoes/escanear": "Aponte a câmera para o QR code da etiqueta e faça a inspeção.",
  "/planta": "Planta baixa do campus com os extintores.",
  "/extintores": "Lista, cadastro, importação e QR code.",
  "/configuracoes": "Intervalo de inspeção e antecedência dos alertas.",
  "/regras-vencimento": "Recarga e teste hidrostático por tipo.",
  "/gestores": "Cadastrar e ativar Gestores.",
  "/inspetores": "Cadastrar e ativar Inspetores.",
  "/checklist": "Itens verificados em cada inspeção.",
};

/** A tarefa mais frequente de cada perfil fica em destaque no topo. */
const PRINCIPAL: Record<Perfil, string> = {
  inspetor: "/inspecoes/escanear",
  gestor: "/extintores",
  admin: "/gestores",
};

const ORIENTACAO: Record<Perfil, string> = {
  inspetor: "Escaneie o QR code da etiqueta para inspecionar um extintor.",
  gestor: "Acompanhe os extintores, a planta e a equipe de inspeção.",
  admin: "Configure a instância do campus e cadastre os Gestores.",
};

/** Atalhos do Inspetor para o modo sem internet (SIPE-23/24): telas que já existem, aqui à vista. */
const EXTRAS_INSPETOR: Atalho[] = [
  {
    caminho: "/inspecoes/offline",
    rotulo: "Inspecionar sem internet",
    descricao: "Para locais sem sinal. A inspeção é enviada depois.",
    Icone: IconeSemInternet,
  },
  {
    caminho: "/inspecoes/pendentes",
    rotulo: "Pendentes de sincronização",
    descricao: "Inspeções salvas no aparelho aguardando envio.",
    Icone: IconeEnviarPendentes,
  },
];

const DATA = new Intl.DateTimeFormat("pt-BR", { weekday: "long", day: "numeric", month: "long", timeZone: "America/Bahia" });

export default async function PaginaInicio() {
  const usuario = await obterUsuarioLogado();
  const atalhos: Atalho[] = rotasDoPerfil(usuario.perfil)
    .filter((rota) => rota.caminho !== "/")
    .map((rota) => ({
      caminho: rota.caminho,
      rotulo: rota.rotulo,
      descricao: DESCRICOES[rota.caminho] ?? "",
      Icone: ICONES_ROTA[rota.icone],
    }));
  const principal = atalhos.find((a) => a.caminho === PRINCIPAL[usuario.perfil]) ?? atalhos[0];
  const demais = [
    ...atalhos.filter((a) => a !== principal),
    ...(usuario.perfil === "inspetor" ? EXTRAS_INSPETOR : []),
  ];
  const hoje = DATA.format(new Date());

  return (
    <div className={estilos.pagina}>
      <header className={estilos.boasVindas}>
        <p className={estilos.data}>{hoje.charAt(0).toUpperCase() + hoje.slice(1)}</p>
        <h1>Olá, {usuario.nome.split(" ")[0]}</h1>
        <p className={estilos.orientacao}>{ORIENTACAO[usuario.perfil]}</p>
      </header>

      {principal && (
        <Link href={principal.caminho} className={estilos.destaque}>
          <span className={estilos.destaqueIcone}>
            <principal.Icone weight="fill" />
          </span>
          <span className={estilos.destaqueTexto}>
            <strong>{principal.rotulo}</strong>
            <small>{principal.descricao}</small>
          </span>
          <span className={estilos.destaqueSeta} aria-hidden="true">
            <IconeAbrir />
          </span>
        </Link>
      )}

      {demais.length > 0 && (
        <section aria-labelledby="titulo-opcoes" className={estilos.opcoes}>
          <h2 id="titulo-opcoes">Outras opções</h2>
          <ul className={`cartao ${estilos.lista}`}>
            {demais.map(({ caminho, rotulo, descricao, Icone }) => (
              <li key={caminho}>
                <Link href={caminho} className={estilos.atalho}>
                  <span className={estilos.icone}>
                    <Icone />
                  </span>
                  <span className={estilos.atalhoTexto}>
                    <strong>{rotulo}</strong>
                    <small>{descricao}</small>
                  </span>
                  <IconeAbrir className={estilos.seta} />
                </Link>
              </li>
            ))}
          </ul>
        </section>
      )}
    </div>
  );
}
