"use client";

import { useRouter } from "next/navigation";
import { useEffect, useRef, useState } from "react";

import { destinoDoCodigo, destinoDoQr, MENSAGEM_QR_INVALIDO } from "@/lib/inspecao";

import { cameraDisponivel, iniciarCameraZxing, motivoSemCamera, type IniciarCamera } from "./camera";
import estilos from "./LeitorQr.module.css";

type EstadoCamera = "abrindo" | "lendo" | "indisponivel";

type Props = {
  /** Substituível nos testes. */
  iniciarCamera?: IniciarCamera;
  temCamera?: () => boolean;
};

/**
 * Tela Escanear: lê o QR da etiqueta pela câmera ou recebe o código digitado, e abre o formulário de inspeção.
 */
export function LeitorQr({ iniciarCamera = iniciarCameraZxing, temCamera = cameraDisponivel }: Props) {
  const router = useRouter();
  const video = useRef<HTMLVideoElement>(null);
  const campoCodigo = useRef<HTMLInputElement>(null);
  const [estado, setEstado] = useState<EstadoCamera>("abrindo");
  const [motivo, setMotivo] = useState("");
  const [qrInvalido, setQrInvalido] = useState(false);
  const [codigo, setCodigo] = useState("");
  const [erroCodigo, setErroCodigo] = useState("");

  useEffect(() => {
    let controle: { parar(): void } | null = null;
    let ativo = true;
    let abriu = false;

    function aoLer(texto: string) {
      const destino = destinoDoQr(texto);
      if (!destino) {
        setQrInvalido(true);
        return;
      }
      if (abriu) return;
      abriu = true;
      controle?.parar();
      router.push(destino);
    }

    function semCamera(mensagem: string) {
      setMotivo(mensagem);
      setEstado("indisponivel");
      campoCodigo.current?.focus();
    }

    if (!temCamera()) {
      semCamera("A câmera só funciona com conexão segura (HTTPS). Digite o código do extintor abaixo.");
      return;
    }
    iniciarCamera(video.current!, aoLer).then(
      (c) => {
        if (ativo) {
          controle = c;
          setEstado("lendo");
        } else {
          c.parar();
        }
      },
      (erro) => ativo && semCamera(motivoSemCamera(erro)),
    );
    return () => {
      ativo = false;
      controle?.parar();
    };
  }, [iniciarCamera, temCamera, router]);

  function abrirPorCodigo(evento: React.FormEvent) {
    evento.preventDefault();
    const destino = destinoDoCodigo(codigo);
    if (!destino) {
      setErroCodigo("Informe o código do extintor.");
      campoCodigo.current?.focus();
      return;
    }
    router.push(destino);
  }

  return (
    <div className={estilos.leitor}>
      {estado === "indisponivel" ? (
        <p className="aviso aviso-alerta" role="alert">
          {motivo}
        </p>
      ) : (
        <div className={estilos.visor}>
          <video ref={video} className={estilos.video} muted playsInline aria-label="Imagem da câmera" />
          <span className={estilos.mira} aria-hidden="true" />
          <p className={estilos.instrucao} aria-live="polite">
            {estado === "abrindo" ? "Abrindo a câmera…" : "Aponte para o QR code da etiqueta do extintor"}
          </p>
        </div>
      )}

      {qrInvalido && estado !== "indisponivel" && (
        <p className="aviso aviso-erro" role="alert">
          {MENSAGEM_QR_INVALIDO}
        </p>
      )}

      <form className={`cartao pilha ${estilos.manual}`} onSubmit={abrirPorCodigo} noValidate>
        <div className="campo">
          <label htmlFor="codigo-extintor">
            {estado === "indisponivel" ? "Código do extintor" : "Sem QR? Digite o código do extintor"}
          </label>
          <input
            ref={campoCodigo}
            id="codigo-extintor"
            value={codigo}
            onChange={(e) => {
              setCodigo(e.target.value);
              setErroCodigo("");
            }}
            autoComplete="off"
            autoCapitalize="characters"
            enterKeyHint="go"
            aria-invalid={!!erroCodigo}
            aria-describedby={erroCodigo ? "erro-codigo" : undefined}
          />
          {erroCodigo && (
            <p id="erro-codigo" className="erro-campo">
              {erroCodigo}
            </p>
          )}
        </div>
        <button type="submit" className="botao botao-primario botao-bloco">
          Abrir inspeção
        </button>
      </form>
    </div>
  );
}
