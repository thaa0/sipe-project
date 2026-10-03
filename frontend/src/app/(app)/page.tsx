import Link from "next/link";

import { ICONES_ROTA } from "@/componentes/Icones";
import { rotasDoPerfil } from "@/lib/permissoes";
import { obterUsuarioLogado } from "@/lib/servidor/usuario-logado";

import estilos from "./inicio.module.css";

const DESCRICOES: Record<string, string> = {
  "/planta": "Planta baixa do campus com os extintores",
  "/extintores": "Lista, cadastro, importação e QR code",
  "/configuracoes": "Intervalo de inspeção e antecedência dos alertas",
  "/regras-vencimento": "Recarga e teste hidrostático por tipo",
  "/gestores": "Cadastrar e ativar Gestores",
  "/inspetores": "Cadastrar e ativar Inspetores",
  "/checklist": "Itens verificados em cada inspeção",
};

export default async function PaginaInicio() {
  const usuario = await obterUsuarioLogado();
  const atalhos = rotasDoPerfil(usuario.perfil).filter((rota) => rota.caminho !== "/");
  return (
    <div className={estilos.pagina}>
      <section className={estilos.boasVindas}>
        <p className={estilos.saudacao}>Olá,</p>
        <h1>{usuario.nome.split(" ")[0]}</h1>
      </section>

      {atalhos.length > 0 ? (
        <ul className={estilos.atalhos}>
          {atalhos.map((rota) => {
            const Icone = ICONES_ROTA[rota.icone];
            return (
              <li key={rota.caminho}>
                <Link href={rota.caminho} className={`cartao ${estilos.atalho}`}>
                  <span className={estilos.icone}>
                    <Icone />
                  </span>
                  <span>
                    <strong>{rota.rotulo}</strong>
                    <small>{DESCRICOES[rota.caminho]}</small>
                  </span>
                </Link>
              </li>
            );
          })}
        </ul>
      ) : (
        <div className={`cartao ${estilos.vazio}`}>
          <h2 className={estilos.subtitulo}>Inspeções</h2>
          <p className={estilos.texto}>
            Em breve você poderá ler o QR code do extintor e registrar a inspeção por aqui.
          </p>
        </div>
      )}
    </div>
  );
}
