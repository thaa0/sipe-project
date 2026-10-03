import type { Metadata } from "next";

import { ListaExtintores } from "@/componentes/extintores/ListaExtintores";
import type { PaginaExtintores } from "@/lib/cliente/modelos";
import { consulta, lerFiltros } from "@/lib/filtrosExtintores";
import { buscarNaApi } from "@/lib/servidor/usuario-logado";

export const metadata: Metadata = { title: "Extintores" };

type Props = { searchParams: Promise<Record<string, string | string[] | undefined>> };

export default async function PaginaExtintores({ searchParams }: Props) {
  const filtros = lerFiltros(await searchParams);
  const pagina = await buscarNaApi<PaginaExtintores>(`extintores${consulta(filtros)}`);
  return <ListaExtintores pagina={pagina} filtros={filtros} />;
}
