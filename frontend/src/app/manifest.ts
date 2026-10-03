import type { MetadataRoute } from "next";

export default function manifest(): MetadataRoute.Manifest {
  return {
    name: "SIPE — Inspeção Preventiva de Extintores",
    short_name: "SIPE",
    description: "Gestão e inspeção preventiva de extintores do campus (IFBA).",
    lang: "pt-BR",
    start_url: "/",
    scope: "/",
    display: "standalone",
    orientation: "portrait",
    background_color: "#f4f6f4",
    theme_color: "#1f6e2c",
    icons: [
      { src: "/icones/icone.svg", sizes: "any", type: "image/svg+xml", purpose: "any" },
      { src: "/icones/icone-maskable.svg", sizes: "any", type: "image/svg+xml", purpose: "maskable" },
    ],
  };
}
