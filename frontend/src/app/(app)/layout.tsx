import { Cabecalho } from "@/componentes/Cabecalho";
import { Navegacao } from "@/componentes/Navegacao";
import { EstadoOffline } from "@/componentes/offline/EstadoOffline";
import { obterUsuarioLogado } from "@/lib/servidor/usuario-logado";

import estilos from "./app.module.css";

export default async function LayoutApp({ children }: { children: React.ReactNode }) {
  const usuario = await obterUsuarioLogado();
  return (
    <div className={estilos.casco}>
      <Cabecalho usuario={usuario}>
        <Navegacao perfil={usuario.perfil} />
      </Cabecalho>
      <main className={estilos.conteudo}>
        {usuario.perfil === "inspetor" && <EstadoOffline />}
        {children}
      </main>
    </div>
  );
}
