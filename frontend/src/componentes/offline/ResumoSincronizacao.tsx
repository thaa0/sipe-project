"use client";

import { dispensarResumo, MENSAGEM_NAO_REGISTRADA, useSincronizacao } from "@/lib/offline/sincronizacao";

import estilos from "./ResumoSincronizacao.module.css";

function plural(n: number, singular: string, varias: string) {
  return `${n} ${n === 1 ? singular : varias}`;
}

/** Resultado da última sincronização (SIPE-24): sincronizadas, não registradas e com erro. */
export function ResumoSincronizacao() {
  const { resumo } = useSincronizacao();
  if (!resumo) {
    return null;
  }
  const { sincronizadas, naoRegistradas, comErro, interrompida } = resumo;
  const temProblema = naoRegistradas.length > 0 || comErro > 0;
  return (
    <div className={`aviso ${temProblema ? "aviso-alerta" : "aviso-sucesso"} ${estilos.resumo}`} role="status">
      <div>
        <p className={estilos.titulo}>
          {[
            plural(sincronizadas, "sincronizada", "sincronizadas"),
            plural(naoRegistradas.length, "não registrada", "não registradas"),
            plural(comErro, "com erro", "com erro"),
          ].join(" · ")}
        </p>
        {naoRegistradas.length > 0 && (
          <p>
            {naoRegistradas.join(", ")}: {MENSAGEM_NAO_REGISTRADA}
          </p>
        )}
        {comErro > 0 && <p>Veja o motivo na lista de pendentes.</p>}
        {interrompida === "sem_rede" && <p>A conexão caiu; o restante será enviado quando ela voltar.</p>}
        {interrompida === "sem_sessao" && <p>Sua sessão terminou. Entre de novo para enviar o restante.</p>}
      </div>
      <button type="button" className="botao botao-secundario" onClick={dispensarResumo}>
        Fechar
      </button>
    </div>
  );
}
