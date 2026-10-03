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
