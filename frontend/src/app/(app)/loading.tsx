import estilos from "./app.module.css";

/** Esqueleto genérico enquanto a página busca os dados no servidor (título + cartões). */
export default function Carregando() {
  return (
    <div className={estilos.estado} role="status" aria-live="polite">
      <span className="visualmente-oculto">Carregando…</span>
      <span className={`esqueleto ${estilos.esqTitulo}`} />
      <span className={`esqueleto ${estilos.esqDescricao}`} />
      {[0, 1, 2].map((i) => (
        <div key={i} className={`cartao ${estilos.esqCartao}`} aria-hidden="true">
          <span className={`esqueleto ${estilos.esqLinha}`} />
          <span className={`esqueleto ${estilos.esqLinhaCurta}`} />
        </div>
      ))}
    </div>
  );
}
