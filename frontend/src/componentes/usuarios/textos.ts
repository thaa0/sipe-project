export type Recurso = "gestores" | "inspetores";

export const TEXTOS: Record<Recurso, { titulo: string; singular: string; descricao: string; vazio: string }> = {
  gestores: {
    titulo: "Gestores",
    singular: "Gestor",
    descricao: "Quem cuida da operação do campus.",
    vazio: "Nenhum Gestor cadastrado ainda.",
  },
  inspetores: {
    titulo: "Inspetores",
    singular: "Inspetor",
    descricao: "Quem registra as inspeções dos extintores.",
    vazio: "Nenhum Inspetor cadastrado ainda.",
  },
};
