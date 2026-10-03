"use client";

import { useEffect, useId, useState } from "react";

import { FotoNaoPreparada, prepararFoto } from "@/lib/foto";

import estilos from "./CampoFoto.module.css";

type Props = {
  /** Foto já redimensionada e comprimida (JPEG ≤ 1 MB), ou null ao remover. */
  aoMudar: (foto: Blob | null) => void;
  /** Avisa enquanto a foto está sendo preparada, para bloquear o envio. */
  aoPreparar?: (preparando: boolean) => void;
};

/**
 * Foto única e opcional (inspeção e ocorrência): câmera ou galeria, com prévia. A imagem é reduzida para no máximo
 * 1280 px e comprimida em JPEG antes de ir para o formulário (Fonte §3.2).
 */
export function CampoFoto({ aoMudar, aoPreparar }: Props) {
  const id = useId();
  const [previa, setPrevia] = useState<string | null>(null);
  const [preparando, setPreparando] = useState(false);
  const [erro, setErro] = useState<string | null>(null);

  useEffect(() => () => void (previa && URL.revokeObjectURL(previa)), [previa]);

  function definirPreparando(valor: boolean) {
    setPreparando(valor);
    aoPreparar?.(valor);
  }

  async function escolher(arquivo: File | undefined) {
    setErro(null);
    if (!arquivo) {
      return;
    }
    definirPreparando(true);
    try {
      const foto = await prepararFoto(arquivo);
      setPrevia(URL.createObjectURL(foto));
      aoMudar(foto);
    } catch (e) {
      setErro(e instanceof FotoNaoPreparada ? e.message : "Não foi possível usar esta foto.");
    } finally {
      definirPreparando(false);
    }
  }

  function remover() {
    setPrevia(null);
    aoMudar(null);
  }

  return (
    <div className="campo">
      <span className={estilos.rotulo}>
        Foto <span className={estilos.opcional}>(opcional)</span>
      </span>
      {previa ? (
        <div className={estilos.foto}>
          {/* eslint-disable-next-line @next/next/no-img-element -- prévia local (blob:) */}
          <img src={previa} alt="Prévia da foto anexada" />
          <button type="button" className="botao botao-perigo-contorno" onClick={remover}>
            Remover foto
          </button>
        </div>
      ) : (
        <label className={`botao botao-secundario ${estilos.escolher}`}>
          {preparando ? "Preparando foto..." : "Tirar ou escolher foto"}
          <input
            type="file"
            accept="image/*"
            capture="environment"
            className="visualmente-oculto"
            disabled={preparando}
            aria-describedby={erro ? `${id}-erro` : undefined}
            onChange={(e) => {
              void escolher(e.target.files?.[0]);
              e.target.value = "";
            }}
          />
        </label>
      )}
      {erro && (
        <span id={`${id}-erro`} className="erro-campo">
          {erro}
        </span>
      )}
    </div>
  );
}
