/**
 * Guarda no aparelho as páginas usadas sem internet e os arquivos estáticos delas (JS e CSS do Next), para o
 * service worker servir quando a rede faltar. Precisa ser chamado online e com sessão (as páginas são protegidas).
 */
export const CACHE_PAGINAS = "sipe-paginas-v1";
export const PAGINAS_OFFLINE = ["/inspecoes/offline", "/inspecoes/pendentes"] as const;

const ESTATICOS = /\/_next\/static\/[^"'\s)\\]+/g;

export async function guardarPaginasOffline(): Promise<void> {
  if (typeof caches === "undefined") {
    return;
  }
  const cache = await caches.open(CACHE_PAGINAS);
  const arquivos = new Set<string>(["/icones/icone.svg", "/manifest.webmanifest"]);
  for (const pagina of PAGINAS_OFFLINE) {
    const resposta = await fetch(pagina, { credentials: "same-origin", cache: "no-store" });
    // Sessão vencida redireciona para o login: não guarda essa página no lugar da certa.
    if (!resposta.ok || resposta.redirected) {
      continue;
    }
    const html = await resposta.clone().text();
    await cache.put(pagina, resposta);
    for (const arquivo of html.match(ESTATICOS) ?? []) {
      arquivos.add(arquivo);
    }
  }
  await Promise.all(
    [...arquivos].map(async (arquivo) => {
      if (!(await cache.match(arquivo))) {
        await cache.add(arquivo).catch(() => undefined);
      }
    }),
  );
}
