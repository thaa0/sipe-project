import { NOME_TIPO_AGENTE, type Extintor } from "@/lib/cliente/modelos";
import { formatarDataSimples } from "@/lib/formatacao";

import estilos from "./CadastroExtintor.module.css";
import { SeloSituacao } from "./SeloSituacao";

/** Código, tipo, situação e próximos vencimentos (usado após cadastrar e após editar). */
export function ResumoExtintor({ extintor }: { extintor: Extintor }) {
  return (
    <>
      <h1 id="resumo-titulo">{extintor.cod_extintor}</h1>
      <p className={estilos.subtitulo}>
        {NOME_TIPO_AGENTE[extintor.tipo_agente]} · {extintor.capacidade} · {extintor.localizacao}
      </p>
      <SeloSituacao situacao={extintor.situacao} />
      <h2 className={estilos.tituloVencimentos}>Próximos vencimentos</h2>
      <dl className={estilos.vencimentos}>
        <div>
          <dt>Recarga</dt>
          <dd>{formatarDataSimples(extintor.vencimentos.recarga)}</dd>
        </div>
        <div>
          <dt>Teste hidrostático</dt>
          <dd>{formatarDataSimples(extintor.vencimentos.teste_hidrostatico)}</dd>
        </div>
        <div>
          <dt>Inspeção</dt>
          <dd>{formatarDataSimples(extintor.vencimentos.inspecao)}</dd>
        </div>
      </dl>
    </>
  );
}
