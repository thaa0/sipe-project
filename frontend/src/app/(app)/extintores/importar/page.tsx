import type { Metadata } from "next";

import { ImportacaoExtintores } from "@/componentes/extintores/ImportacaoExtintores";

export const metadata: Metadata = { title: "Importar extintores" };

export default function PaginaImportarExtintores() {
  return <ImportacaoExtintores />;
}
