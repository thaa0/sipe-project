import { redirect } from "next/navigation";

/** Até a lista de extintores (SIPE-15), a seção abre direto no cadastro. */
export default function PaginaExtintores() {
  redirect("/extintores/novo");
}
