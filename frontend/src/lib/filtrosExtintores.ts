/**
 * Filtros da lista de extintores, mantidos na URL (?q=&situacao=&tipo_agente=&ativo=&page=).
 */
export type FiltrosExtintores = {
  q: string;
  situacao: string;
  tipo_agente: string;
  ativo: string;
  page: number;
};

const SITUACOES = ["em_dia", "vencido", "pendente_recarga"];
const TIPOS = ["po_quimico", "agua", "co2"];
const ATIVOS = ["true", "false", "todos"];

type Parametros = Record<string, string | string[] | undefined>;

function texto(valor: string | string[] | undefined): string {
  return (Array.isArray(valor) ? valor[0] : valor)?.trim() ?? "";
}

/** Lê os filtros da URL, ignorando valores desconhecidos. */
export function lerFiltros(parametros: Parametros): FiltrosExtintores {
  const situacao = texto(parametros.situacao);
  const tipo = texto(parametros.tipo_agente);
  const ativo = texto(parametros.ativo);
  const pagina = Number.parseInt(texto(parametros.page), 10);
  return {
    q: texto(parametros.q).slice(0, 100),
    situacao: SITUACOES.includes(situacao) ? situacao : "",
    tipo_agente: TIPOS.includes(tipo) ? tipo : "",
    ativo: ATIVOS.includes(ativo) ? ativo : "true",
    page: Number.isFinite(pagina) && pagina > 0 ? pagina : 1,
  };
}

/** Query string só com o que difere do padrão. */
export function consulta(filtros: FiltrosExtintores, alteracoes: Partial<FiltrosExtintores> = {}): string {
  const final = { ...filtros, ...alteracoes };
  const parametros = new URLSearchParams();
  if (final.q) parametros.set("q", final.q);
  if (final.situacao) parametros.set("situacao", final.situacao);
  if (final.tipo_agente) parametros.set("tipo_agente", final.tipo_agente);
  if (final.ativo !== "true") parametros.set("ativo", final.ativo);
  if (final.page > 1) parametros.set("page", String(final.page));
  const texto = parametros.toString();
  return texto ? `?${texto}` : "";
}
