export function SeloDesativado() {
  return (
    <span
      style={{
        display: "inline-block",
        padding: "4px 10px",
        borderRadius: 999,
        background: "var(--superficie-2)",
        border: "1px solid var(--borda)",
        color: "var(--texto-suave)",
        fontWeight: 700,
        fontSize: "0.85rem",
      }}
    >
      Desativado
    </span>
  );
}
