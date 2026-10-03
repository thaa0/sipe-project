import type { Usuario } from "@/lib/cliente/modelos";
import { formatarData } from "@/lib/formatacao";

import { Interruptor } from "./Interruptor";
import estilos from "./ListaUsuarios.module.css";

type Props = {
  usuarios: Usuario[];
  idUsuarioLogado: string;
  alterando: string | null;
  textoVazio: string;
  aoAlternar: (usuario: Usuario) => void;
};

/**
 * Lista em cartões (celular) que vira tabela a partir de 768px.
 */
export function ListaUsuarios({ usuarios, idUsuarioLogado, alterando, textoVazio, aoAlternar }: Props) {
  if (usuarios.length === 0) {
    return <p className={`cartao ${estilos.vazio}`}>{textoVazio}</p>;
  }
  return (
    <table className={estilos.tabela}>
      <thead>
        <tr>
          <th scope="col">Nome</th>
          <th scope="col">E-mail</th>
          <th scope="col">Cadastro</th>
          <th scope="col">Situação</th>
        </tr>
      </thead>
      <tbody>
        {usuarios.map((usuario) => {
          const proprio = usuario.id_usuario === idUsuarioLogado;
          return (
            <tr key={usuario.id_usuario} className={usuario.ativo ? undefined : estilos.inativo}>
              <td className={estilos.nome}>{usuario.nome}</td>
              <td className={estilos.email}>{usuario.email}</td>
              <td className={estilos.data} data-rotulo="Cadastro">
                {formatarData(usuario.criado_em)}
              </td>
              <td className={estilos.situacao}>
                <Interruptor
                  ligado={usuario.ativo}
                  rotulo={usuario.ativo ? "Ativo" : "Inativo"}
                  descricao={`Situação de ${usuario.nome}`}
                  desabilitado={proprio || alterando === usuario.id_usuario}
                  aoAlternar={() => aoAlternar(usuario)}
                />
              </td>
            </tr>
          );
        })}
      </tbody>
    </table>
  );
}
