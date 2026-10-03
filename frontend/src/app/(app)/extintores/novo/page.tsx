import type { Metadata } from "next";

import { CadastroExtintor } from "@/componentes/extintores/CadastroExtintor";

export const metadata: Metadata = { title: "Novo extintor" };

export default function PaginaNovoExtintor() {
  return <CadastroExtintor />;
}
