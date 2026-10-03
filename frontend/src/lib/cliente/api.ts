/**
 * Chamadas do navegador ao BFF (/api/...). O navegador nunca vê tokens: a sessão vai nos cookies httpOnly.
 */
export type DetalheErro = { campo: string | null; mensagem: string; linha?: number; coluna?: string };

export class ErroApi extends Error {
  constructor(
    readonly status: number,
    readonly codigo: string,
    mensagem: string,
    readonly detalhes: DetalheErro[] = [],
  ) {
    super(mensagem);
  }
}

/** Navegação usada nos redirecionamentos de sessão; substituível nos testes. */
export const navegacao = {
  ir(url: string) {
    window.location.assign(url);
  },
};

async function requisitar(caminho: string, init: RequestInit, aceita = "application/json"): Promise<Response> {
  let resposta: Response;
  try {
    resposta = await fetch(`/api/${caminho.replace(/^\//, "")}`, {
      ...init,
      // Em FormData (upload) o navegador define o content-type com o boundary.
      headers: { accept: aceita, ...(typeof init.body === "string" ? { "content-type": "application/json" } : {}) },
      cache: "no-store",
    });
  } catch {
    throw new ErroApi(0, "SEM_CONEXAO", "Não foi possível conectar. Verifique sua internet e tente novamente.");
  }
  if (resposta.status === 401) {
    navegacao.ir(`/login?destino=${encodeURIComponent(window.location.pathname)}`);
  } else if (resposta.status === 403) {
    navegacao.ir("/acesso-negado");
  }
  if (!resposta.ok) {
    const erro = await resposta.json().catch(() => null);
    throw new ErroApi(
      resposta.status,
      erro?.codigo ?? "ERRO_INESPERADO",
      erro?.mensagem ?? "Algo deu errado. Tente novamente.",
      erro?.detalhes ?? [],
    );
  }
  return resposta;
}

/** POST com corpo JSON que devolve um arquivo (ex.: PDF). Aceita JSON também, para a resposta de erro. */
export async function baixarArquivo(caminho: string, corpo: unknown, tipo = "application/pdf"): Promise<Blob> {
  const resposta = await requisitar(caminho, { method: "POST", body: JSON.stringify(corpo) }, `${tipo}, application/json`);
  return resposta.blob();
}

/** Faz o navegador salvar o arquivo com o nome informado. */
export function salvarArquivo(conteudo: Blob, nome: string): void {
  const url = URL.createObjectURL(conteudo);
  const link = document.createElement("a");
  link.href = url;
  link.download = nome;
  document.body.appendChild(link);
  link.click();
  link.remove();
  setTimeout(() => URL.revokeObjectURL(url), 1000);
}

export async function chamarApi<T>(caminho: string, init: RequestInit = {}): Promise<T> {
  const resposta = await requisitar(caminho, init);
  return (resposta.status === 204 ? undefined : await resposta.json()) as T;
}

export function enviarJson<T>(caminho: string, metodo: "POST" | "PATCH" | "PUT", corpo: unknown): Promise<T> {
  return chamarApi<T>(caminho, { method: metodo, body: JSON.stringify(corpo) });
}

/** Envia um arquivo em multipart/form-data. */
export function enviarArquivo<T>(caminho: string, campo: string, arquivo: File, metodo: "POST" | "PUT" = "POST"): Promise<T> {
  const dados = new FormData();
  dados.append(campo, arquivo);
  return chamarApi<T>(caminho, { method: metodo, body: dados });
}
