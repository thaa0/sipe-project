import type { StatusGeral } from "@/lib/cliente/modelos";

import { IconeAlerta, IconeEmDia } from "../Icones";

/** Resultado da inspeção com cor + ícone + texto, no mesmo padrão da situação do extintor. */
export function SeloStatusInspecao({ status }: { status: StatusGeral }) {
  return status === "conforme" ? (
    <span className="selo selo-em_dia">
      <IconeEmDia />
      Conforme
    </span>
  ) : (
    <span className="selo selo-vencido">
      <IconeAlerta />
      Não conforme
    </span>
  );
}
