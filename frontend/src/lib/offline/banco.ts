/**
 * Banco local do aparelho (IndexedDB "sipe"), usado só pelo modo offline das inspeções (SIPE-23).
 * - Inspecao_Pendente: fila de inspeções feitas sem internet (campos da Fonte §8).
 * - Checklist_Cache: último checklist ativo baixado online, para montar o formulário sem rede.
 */
export const NOME_BANCO = "sipe";
export const VERSAO_BANCO = 1;
export const STORE_PENDENTES = "Inspecao_Pendente";
export const STORE_CHECKLIST = "Checklist_Cache";

let conexao: Promise<IDBDatabase> | null = null;

export function abrirBanco(): Promise<IDBDatabase> {
  conexao ??= new Promise((resolver, rejeitar) => {
    const pedido = indexedDB.open(NOME_BANCO, VERSAO_BANCO);
    pedido.onupgradeneeded = () => {
      const banco = pedido.result;
      if (!banco.objectStoreNames.contains(STORE_PENDENTES)) {
        banco.createObjectStore(STORE_PENDENTES, { keyPath: "id_local", autoIncrement: true });
      }
      if (!banco.objectStoreNames.contains(STORE_CHECKLIST)) {
        banco.createObjectStore(STORE_CHECKLIST, { keyPath: "chave" });
      }
    };
    pedido.onsuccess = () => resolver(pedido.result);
    pedido.onerror = () => {
      conexao = null;
      rejeitar(pedido.error);
    };
  });
  return conexao;
}

/** Só para testes: fecha e esquece a conexão (o banco é recriado a cada teste). */
export async function fecharBanco(): Promise<void> {
  if (conexao) {
    (await conexao).close();
    conexao = null;
  }
}

/** Executa uma operação numa store e devolve o resultado quando a transação conclui. */
export async function operar<T>(
  store: string,
  modo: IDBTransactionMode,
  operacao: (s: IDBObjectStore) => IDBRequest<T>,
): Promise<T> {
  const banco = await abrirBanco();
  return new Promise((resolver, rejeitar) => {
    const transacao = banco.transaction(store, modo);
    const pedido = operacao(transacao.objectStore(store));
    transacao.oncomplete = () => resolver(pedido.result);
    transacao.onerror = () => rejeitar(transacao.error);
    transacao.onabort = () => rejeitar(transacao.error);
  });
}

/** Lê e altera um registro na mesma transação: não recria o registro se ele foi apagado nesse meio-tempo. */
export async function alterar<T>(store: string, chave: IDBValidKey, mudar: (atual: T) => T): Promise<void> {
  const banco = await abrirBanco();
  return new Promise((resolver, rejeitar) => {
    const transacao = banco.transaction(store, "readwrite");
    const objetos = transacao.objectStore(store);
    const leitura = objetos.get(chave);
    leitura.onsuccess = () => {
      if (leitura.result !== undefined) {
        objetos.put(mudar(leitura.result as T));
      }
    };
    transacao.oncomplete = () => resolver();
    transacao.onerror = () => rejeitar(transacao.error);
    transacao.onabort = () => rejeitar(transacao.error);
  });
}
