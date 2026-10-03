import { NOME_STATUS_ITEM, type StatusItem } from "@/lib/cliente/modelos";

import { IconeAlerta, IconeEmDia, IconeInativo } from "../Icones";

const ESTILO: Record<StatusItem, { classe: string; Icone: typeof IconeEmDia }> = {
  conforme: { classe: "selo-em_dia", Icone: IconeEmDia },
  nao_conforme: { classe: "selo-vencido", Icone: IconeAlerta },
  nao_aplicavel: { classe: "selo-desativado", Icone: IconeInativo },
};

/** Resposta de um item do checklist com cor + ícone + texto. */
export function SeloStatusItem({ status }: { status: StatusItem }) {
  const { classe, Icone } = ESTILO[status];
  return (
    <span className={`selo ${classe}`}>
      <Icone />
      {NOME_STATUS_ITEM[status]}
    </span>
  );
}
