import estilos from "./Interruptor.module.css";

type Props = {
  ligado: boolean;
  rotulo: string;
  descricao: string;
  desabilitado?: boolean;
  aoAlternar: () => void;
};

/** Interruptor acessível (role="switch"). */
export function Interruptor({ ligado, rotulo, descricao, desabilitado, aoAlternar }: Props) {
  return (
    <button
      type="button"
      role="switch"
      aria-checked={ligado}
      aria-label={descricao}
      disabled={desabilitado}
      onClick={aoAlternar}
      className={estilos.interruptor}
    >
      <span className={estilos.trilho} aria-hidden="true">
        <span className={estilos.botao} />
      </span>
      <span className={estilos.rotulo}>{rotulo}</span>
    </button>
  );
}
