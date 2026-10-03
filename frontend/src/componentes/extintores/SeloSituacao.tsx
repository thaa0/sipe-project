import { NOME_SITUACAO, type SituacaoExtintor } from "@/lib/cliente/modelos";

const CORES: Record<SituacaoExtintor, { fundo: string; texto: string }> = {
  em_dia: { fundo: "var(--sucesso-fundo)", texto: "var(--sucesso)" },
  vencido: { fundo: "var(--erro-fundo)", texto: "var(--erro)" },
  pendente_recarga: { fundo: "var(--aviso-fundo)", texto: "var(--texto)" },
};

export function SeloSituacao({ situacao }: { situacao: SituacaoExtintor }) {
  const cor = CORES[situacao];
  return (
    <span
      style={{
        display: "inline-block",
        padding: "4px 10px",
        borderRadius: 999,
        background: cor.fundo,
        color: cor.texto,
        fontWeight: 700,
        fontSize: "0.85rem",
      }}
    >
      {NOME_SITUACAO[situacao]}
    </span>
  );
}
