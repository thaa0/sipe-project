import type { Icon as IconePhosphor, IconProps, IconWeight } from "@phosphor-icons/react";
import {
  ArrowClockwise,
  CalendarCheck,
  CaretDown,
  CaretRight,
  CloudArrowUp,
  CaretUp,
  CheckCircle,
  ClockCounterClockwise,
  DotsThreeOutline,
  FireExtinguisher,
  GearSix,
  House,
  IdentificationBadge,
  ListChecks,
  LockSimple,
  MapTrifold,
  MinusCircle,
  PencilSimple,
  Plus,
  QrCode,
  SignOut,
  UsersThree,
  WarningCircle,
  WifiSlash,
  X,
} from "@phosphor-icons/react/dist/ssr";

/**
 * Ícones do SIPE: família única Phosphor (entrada SSR, serve a Server e Client Components).
 * Os nomes exportados são os mesmos de antes do redesign; todos decorativos (aria-hidden), o texto vem do lado.
 * `width`/`height` continuam aceitos (viram o tamanho); `weight` permite o ícone preenchido no item ativo do menu.
 */
type Props = Omit<IconProps, "ref"> & { width?: number | string; height?: number | string };

function icone(Base: IconePhosphor, pesoPadrao: IconWeight = "regular") {
  function Icone({ width, height, size, weight, ...resto }: Props) {
    return <Base size={size ?? width ?? height ?? 24} weight={weight ?? pesoPadrao} aria-hidden {...resto} />;
  }
  Icone.displayName = `Icone(${Base.displayName ?? "Phosphor"})`;
  return Icone;
}

/** Marca do SIPE (logo): extintor preenchido. */
export const IconeExtintor = icone(FireExtinguisher, "fill");
/** Extintor em traço, no estilo dos ícones do menu. */
export const IconeExtintorMenu = icone(FireExtinguisher);
export const IconePlanta = icone(MapTrifold);
export const IconeMaisMenu = icone(DotsThreeOutline);
export const IconeInicio = icone(House);
export const IconeConfiguracoes = icone(GearSix);
export const IconePrazos = icone(CalendarCheck);
export const IconeGestores = icone(UsersThree);
export const IconeInspetores = icone(IdentificationBadge);
export const IconeChecklist = icone(ListChecks);
export const IconeEscanear = icone(QrCode);
export const IconeSubir = icone(CaretUp, "bold");
export const IconeDescer = icone(CaretDown, "bold");
export const IconeEditar = icone(PencilSimple);
export const IconeSair = icone(SignOut);
export const IconeMais = icone(Plus, "bold");
export const IconeCadeado = icone(LockSimple);

/* Situação (selos): preenchidos, para ler bem em 16px junto do texto. */
export const IconeEmDia = icone(CheckCircle, "fill");
export const IconeAlerta = icone(WarningCircle, "fill");
export const IconeRelogio = icone(ClockCounterClockwise, "bold");
export const IconeInativo = icone(MinusCircle, "fill");

export const IconeFechar = icone(X, "bold");
export const IconeAbrir = icone(CaretRight, "bold");
export const IconeSemInternet = icone(WifiSlash);
export const IconeEnviarPendentes = icone(CloudArrowUp);
export const IconeRecarregar = icone(ArrowClockwise, "bold");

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
