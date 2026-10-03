import type { Perfil } from "@/lib/permissoes";

export type Usuario = {
  id_usuario: string;
  nome: string;
  email: string;
  perfil: Perfil;
  ativo: boolean;
  criado_em: string;
};

export type UsuarioLogado = Pick<Usuario, "id_usuario" | "nome" | "email" | "perfil">;

export type Configuracao = {
  frequencia_inspecao_dias: number;
  dias_antecedencia_alerta: number;
  atualizado_em: string;
};

export type TipoAgente = "po_quimico" | "agua" | "co2";

export type RegraVencimento = {
  id_regra: string;
  tipo_agente: TipoAgente;
  prazo_recarga_meses: number;
  prazo_teste_hidrostatico_meses: number;
};

export const NOME_TIPO_AGENTE: Record<TipoAgente, string> = {
  po_quimico: "Pó químico",
  agua: "Água",
  co2: "CO2",
};

export type ItemChecklist = {
  id_item_checklist: string;
  descricao: string;
  ordem: number;
  ativo: boolean;
  criado_em: string;
};

export type SituacaoExtintor = "em_dia" | "vencido" | "pendente_recarga";

export const NOME_SITUACAO: Record<SituacaoExtintor, string> = {
  em_dia: "Em dia",
  vencido: "Vencido",
  pendente_recarga: "Pendente de recarga",
};

export type Extintor = {
  id_extintor: string;
  cod_extintor: string;
  tipo_agente: TipoAgente;
  capacidade: string;
  data_fabricacao: string;
  data_ultima_recarga: string | null;
  data_ultimo_teste_hidrostatico: string | null;
  data_ultima_inspecao: string;
  localizacao: string;
  posicao_x: number | null;
  posicao_y: number | null;
  situacao: SituacaoExtintor;
  ativo: boolean;
  criado_em: string;
  vencimentos: { recarga: string; teste_hidrostatico: string; inspecao: string };
};

export type PaginaExtintores = {
  itens: Extintor[];
  pagina: number;
  tamanho: number;
  total: number;
  total_paginas: number;
};

export type MetadadosPlanta = { tipo_mime: string; tamanho_bytes: number; atualizado_em: string };

export type MarcadorPlanta = {
  id_extintor: string;
  cod_extintor: string;
  posicao_x: number;
  posicao_y: number;
  situacao: SituacaoExtintor;
};

/** O que o formulário de inspeção recebe ao ler o QR ou digitar o código (SIPE-20). */
export type ContextoInspecao = {
  id_extintor: string;
  cod_extintor: string;
  tipo_agente: TipoAgente;
  capacidade: string;
  localizacao: string;
  /** Se já tem ponto na planta; sem ponto, o Inspetor pode marcar durante a inspeção (SIPE-31). */
  posicionado: boolean;
  checklist: { id_item_checklist: string; descricao: string; ordem: number }[];
};

export type StatusItem = "conforme" | "nao_conforme" | "nao_aplicavel";

export const NOME_STATUS_ITEM: Record<StatusItem, string> = {
  conforme: "Conforme",
  nao_conforme: "Não conforme",
  nao_aplicavel: "Não aplicável",
};

export type StatusGeral = "conforme" | "nao_conforme";

/** Resposta do registro de inspeção (SIPE-21). */
export type InspecaoRegistrada = { id_inspecao: string; status_geral: StatusGeral };

/** Página do histórico de inspeções de um extintor (SIPE-22). */
export type HistoricoInspecoes = {
  extintor: { id_extintor: string; cod_extintor: string };
  itens: { id_inspecao: string; data_inspecao: string; inspetor: { nome: string }; status_geral: StatusGeral }[];
  pagina: number;
  tamanho: number;
  total: number;
  total_paginas: number;
};

/** Inspeção completa: itens com o texto da época (SIPE-22). */
export type DetalheInspecao = {
  id_inspecao: string;
  extintor: { id_extintor: string; cod_extintor: string };
  inspetor: { nome: string };
  data_inspecao: string;
  status_geral: StatusGeral;
  observacao_geral: string | null;
  recarga_realizada_em: string | null;
  teste_hidrostatico_realizado_em: string | null;
  tem_foto: boolean;
  criado_em: string;
  itens: { id_item_checklist: string; descricao_item: string; status: StatusItem; observacao: string | null }[];
};

export type TipoOcorrencia = "uso_emergencial" | "dano" | "extravio_furto" | "outro";

export const NOME_TIPO_OCORRENCIA: Record<TipoOcorrencia, string> = {
  uso_emergencial: "Uso emergencial",
  dano: "Dano",
  extravio_furto: "Extravio ou furto",
  outro: "Outro",
};
