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
