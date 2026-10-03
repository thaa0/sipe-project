/*
 * SIPE — service worker.
 * - App shell (SIPE-01): navegação vai à rede; sem rede, mostra uma página guardada.
 * - Inspeção offline (SIPE-23): as páginas /inspecoes/offline e /inspecoes/pendentes são guardadas pelo próprio app
 *   (cache "sipe-paginas-v1", ver src/lib/offline/paginas.ts) quando o Inspetor está online. Sem rede, abrir o app,
 *   escanear ou qualquer tela de inspeção leva à inspeção offline; o resto mostra a página /offline.
 * - Arquivos estáticos do Next (/_next/static, com hash no nome) vêm do cache primeiro e são guardados ao passar.
 */
const CACHE_SHELL = "sipe-shell-v2";
const CACHE_ESTATICOS = "sipe-estaticos-v1";
const CACHE_PAGINAS = "sipe-paginas-v1";
const CACHES_ATUAIS = [CACHE_SHELL, CACHE_ESTATICOS, CACHE_PAGINAS];
const SHELL = ["/offline", "/icones/icone.svg", "/manifest.webmanifest"];
const PAGINA_INSPECAO_OFFLINE = "/inspecoes/offline";

self.addEventListener("install", (evento) => {
  evento.waitUntil(
    caches
      .open(CACHE_SHELL)
      .then((cache) => cache.addAll(SHELL))
      .then(() => self.skipWaiting()),
  );
});

self.addEventListener("activate", (evento) => {
  evento.waitUntil(
    caches
      .keys()
      .then((chaves) => Promise.all(chaves.filter((c) => !CACHES_ATUAIS.includes(c)).map((c) => caches.delete(c))))
      .then(() => self.clients.claim()),
  );
});

self.addEventListener("fetch", (evento) => {
  const pedido = evento.request;
  if (pedido.method !== "GET") {
    return;
  }
  const url = new URL(pedido.url);
  if (url.origin !== self.location.origin) {
    return;
  }
  if (pedido.mode === "navigate") {
    evento.respondWith(navegar(pedido, url));
  } else if (url.pathname.startsWith("/_next/static/") || url.pathname.startsWith("/icones/")) {
    evento.respondWith(estatico(pedido));
  }
});

async function navegar(pedido, url) {
  try {
    return await fetch(pedido);
  } catch {
    const guardada = await caches.match(url.pathname, { ignoreSearch: true });
    if (guardada) {
      return guardada;
    }
    // Sem rede no início do app ou numa tela de inspeção: vai para a inspeção offline, levando o QR/código lido.
    if (url.pathname === "/" || url.pathname.startsWith("/inspecoes")) {
      const offline = await caches.match(PAGINA_INSPECAO_OFFLINE);
      if (offline) {
        const destino = new URL(PAGINA_INSPECAO_OFFLINE, url.origin);
        if (url.pathname === "/inspecoes/nova") {
          destino.search = url.search;
        }
        return Response.redirect(destino.href, 302);
      }
    }
    return (await caches.match("/offline")) ?? Response.error();
  }
}

async function estatico(pedido) {
  const guardado = await caches.match(pedido);
  if (guardado) {
    return guardado;
  }
  const resposta = await fetch(pedido);
  if (resposta.ok) {
    const copia = resposta.clone();
    caches.open(CACHE_ESTATICOS).then((cache) => cache.put(pedido, copia));
  }
  return resposta;
}
