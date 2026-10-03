import type { SVGProps } from "react";

type Props = SVGProps<SVGSVGElement>;

const base = {
  width: 24,
  height: 24,
  viewBox: "0 0 24 24",
  fill: "none",
  stroke: "currentColor",
  strokeWidth: 2,
  strokeLinecap: "round" as const,
  strokeLinejoin: "round" as const,
  "aria-hidden": true,
};

/** Marca do SIPE: um extintor estilizado. */
export function IconeExtintor(props: Props) {
  return (
    <svg {...base} viewBox="0 0 32 32" stroke="none" {...props}>
      <path d="M13 3h6v3h-6z" fill="currentColor" opacity="0.85" />
      <path d="M19 4.5h4.5a2.5 2.5 0 0 1 2.5 2.5v2" stroke="currentColor" strokeWidth="2" fill="none" />
      <rect x="9" y="7" width="14" height="22" rx="6" fill="currentColor" />
      <rect x="11.5" y="14" width="9" height="6" rx="1.5" fill="#fff" opacity="0.9" />
    </svg>
  );
}

/** Extintor em traço, no estilo dos ícones do menu. */
export function IconeExtintorMenu(props: Props) {
  return (
    <svg {...base} {...props}>
      <path d="M10 3h4v2.5h-4z" />
      <path d="M14 4h3.5a2 2 0 0 1 2 2v1.5" />
      <rect x="7.5" y="6" width="9" height="15" rx="4" />
      <path d="M10 11.5h4v3h-4z" />
    </svg>
  );
}

export function IconePlanta(props: Props) {
  return (
    <svg {...base} {...props}>
      <path d="M3 5.5 9 3l6 2.5L21 3v15.5L15 21l-6-2.5L3 21z" />
      <path d="M9 3v15.5M15 5.5V21" />
    </svg>
  );
}

export function IconeMaisMenu(props: Props) {
  return (
    <svg {...base} {...props}>
      <circle cx="5" cy="12" r="1.5" />
      <circle cx="12" cy="12" r="1.5" />
      <circle cx="19" cy="12" r="1.5" />
    </svg>
  );
}

export function IconeInicio(props: Props) {
  return (
    <svg {...base} {...props}>
      <path d="M3 10.5 12 3l9 7.5" />
      <path d="M5 9.5V20h5v-6h4v6h5V9.5" />
    </svg>
  );
}

export function IconeConfiguracoes(props: Props) {
  return (
    <svg {...base} {...props}>
      <path d="M4 7h10M18 7h2M4 17h4M12 17h8" />
      <circle cx="16" cy="7" r="2" />
      <circle cx="10" cy="17" r="2" />
    </svg>
  );
}

export function IconePrazos(props: Props) {
  return (
    <svg {...base} {...props}>
      <rect x="3" y="5" width="18" height="16" rx="2" />
      <path d="M8 3v4M16 3v4M3 10h18" />
      <path d="M12 13v3l2 1.5" />
    </svg>
  );
}

export function IconeGestores(props: Props) {
  return (
    <svg {...base} {...props}>
      <circle cx="12" cy="8" r="4" />
      <path d="M4 21c0-4 3.6-6.5 8-6.5s8 2.5 8 6.5" />
      <path d="m15.5 3.5 1 1.5 1.8.3-1.3 1.3.3 1.8-1.8-.9" />
    </svg>
  );
}

export function IconeInspetores(props: Props) {
  return (
    <svg {...base} {...props}>
      <rect x="5" y="4" width="14" height="17" rx="2" />
      <path d="M9 4V3h6v1" />
      <path d="m9 13 2 2 4-4" />
    </svg>
  );
}

export function IconeChecklist(props: Props) {
  return (
    <svg {...base} {...props}>
      <path d="M10 6h10M10 12h10M10 18h10" />
      <path d="m3.5 6 1.5 1.5L7.5 5M3.5 12l1.5 1.5L7.5 11" />
      <circle cx="5.5" cy="18" r="1.5" />
    </svg>
  );
}

/** Leitura de QR code: moldura do visor com um código no centro. */
export function IconeEscanear(props: Props) {
  return (
    <svg {...base} {...props}>
      <path d="M4 8V5a1 1 0 0 1 1-1h3M16 4h3a1 1 0 0 1 1 1v3M20 16v3a1 1 0 0 1-1 1h-3M8 20H5a1 1 0 0 1-1-1v-3" />
      <path d="M9 9h2v2H9zM13 9h2v2h-2zM9 13h2v2H9zM13 13h2v2h-2z" />
    </svg>
  );
}

export function IconeSubir(props: Props) {
  return (
    <svg {...base} {...props}>
      <path d="m6 15 6-6 6 6" />
    </svg>
  );
}

export function IconeDescer(props: Props) {
  return (
    <svg {...base} {...props}>
      <path d="m6 9 6 6 6-6" />
    </svg>
  );
}

export function IconeEditar(props: Props) {
  return (
    <svg {...base} {...props}>
      <path d="M4 20h4L19 9l-4-4L4 16z" />
      <path d="m13.5 6.5 4 4" />
    </svg>
  );
}

export function IconeSair(props: Props) {
  return (
    <svg {...base} {...props}>
      <path d="M15 4h3a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2h-3" />
      <path d="M10 8l-4 4 4 4M6 12h10" />
    </svg>
  );
}

export function IconeMais(props: Props) {
  return (
    <svg {...base} {...props}>
      <path d="M12 5v14M5 12h14" />
    </svg>
  );
}

export function IconeCadeado(props: Props) {
  return (
    <svg {...base} {...props}>
      <rect x="5" y="10" width="14" height="11" rx="2" />
      <path d="M8 10V7a4 4 0 0 1 8 0v3" />
    </svg>
  );
}

/* Situação do extintor: sempre junto do texto (cor + ícone + texto). */
export function IconeEmDia(props: Props) {
  return (
    <svg {...base} {...props}>
      <circle cx="12" cy="12" r="9" />
      <path d="m8 12.5 2.5 2.5L16 9.5" />
    </svg>
  );
}

export function IconeAlerta(props: Props) {
  return (
    <svg {...base} {...props}>
      <path d="M10.3 4.2 2.6 18a2 2 0 0 0 1.7 3h15.4a2 2 0 0 0 1.7-3L13.7 4.2a2 2 0 0 0-3.4 0z" />
      <path d="M12 9.5v4.5M12 17.5h.01" />
    </svg>
  );
}

export function IconeRelogio(props: Props) {
  return (
    <svg {...base} {...props}>
      <circle cx="12" cy="12" r="9" />
      <path d="M12 7v5l3 2" />
    </svg>
  );
}

export function IconeInativo(props: Props) {
  return (
    <svg {...base} {...props}>
      <circle cx="12" cy="12" r="9" />
      <path d="m5.6 5.6 12.8 12.8" />
    </svg>
  );
}

export function IconeFechar(props: Props) {
  return (
    <svg {...base} {...props}>
      <path d="M6 6l12 12M18 6 6 18" />
    </svg>
  );
}

export function IconeRecarregar(props: Props) {
  return (
    <svg {...base} {...props}>
      <path d="M20 12a8 8 0 1 1-2.3-5.6" />
      <path d="M20 4v5h-5" />
    </svg>
  );
}

export const ICONES_ROTA = {
  inicio: IconeInicio,
  escanear: IconeEscanear,
  extintores: IconeExtintorMenu,
  planta: IconePlanta,
  configuracoes: IconeConfiguracoes,
  prazos: IconePrazos,
  gestores: IconeGestores,
  inspetores: IconeInspetores,
  checklist: IconeChecklist,
} as const;
