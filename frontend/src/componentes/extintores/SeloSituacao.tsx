import { NOME_SITUACAO, type SituacaoExtintor } from "@/lib/cliente/modelos";

import { IconeAlerta, IconeEmDia, IconeRelogio } from "../Icones";

const ICONES: Record<SituacaoExtintor, typeof IconeEmDia> = {
  em_dia: IconeEmDia,
  vencido: IconeAlerta,
  pendente_recarga: IconeRelogio,
};

/** Situação com cor + ícone + texto (o texto é o que conta para leitores de tela). */
export function SeloSituacao({ situacao }: { situacao: SituacaoExtintor }) {
  const Icone = ICONES[situacao];
  return (
    <span className={`selo selo-${situacao}`}>
      <Icone />
      {NOME_SITUACAO[situacao]}
    </span>
  );
}
