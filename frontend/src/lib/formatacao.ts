const FUSO = "America/Bahia";
const DATA = new Intl.DateTimeFormat("pt-BR", { dateStyle: "short", timeZone: FUSO });
const HORA = new Intl.DateTimeFormat("pt-BR", { timeStyle: "short", timeZone: FUSO });

/** Ex.: "03/10/2026" */
export function formatarData(iso: string): string {
  return DATA.format(new Date(iso));
}

/** Ex.: "03/10/2026 às 09:15" */
export function formatarDataHora(iso: string): string {
  const data = new Date(iso);
  return `${DATA.format(data)} às ${HORA.format(data)}`;
}

/** Data sem hora vinda da API (AAAA-MM-DD) → "03/10/2026", sem conversão de fuso. */
export function formatarDataSimples(data: string): string {
  const [ano, mes, dia] = data.split("-");
  return `${dia}/${mes}/${ano}`;
}
