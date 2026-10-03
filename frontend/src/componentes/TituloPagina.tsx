import estilos from "./TituloPagina.module.css";

type Props = { titulo: string; descricao?: string; acao?: React.ReactNode };

export function TituloPagina({ titulo, descricao, acao }: Props) {
  return (
    <div className={estilos.titulo}>
      <div className={estilos.textos}>
        <h1>{titulo}</h1>
        {descricao && <p>{descricao}</p>}
      </div>
      {acao && <div className={estilos.acao}>{acao}</div>}
    </div>
  );
}
