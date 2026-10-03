/*
 * SIPE — service worker mínimo (SIPE-01): só o app shell.
 * Navegação vai sempre à rede (dados e sessão são do servidor); sem rede, mostra a página /offline em cache.
 * A fila offline de inspeções (IndexedDB) entra na SIPE-23.
 */
const CACHE = "sipe-shell-v1";
const SHELL = ["/offline", "/icones/icone.svg", "/manifest.webmanifest"];

self.addEventListener("install", (evento) => {
  evento.waitUntil(caches.open(CACHE).then((cache) => cache.addAll(SHELL)).then(() => self.skipWaiting()));
});

self.addEventListener("activate", (evento) => {
  evento.waitUntil(
    caches
      .keys()
      .then((chaves) => Promise.all(chaves.filter((chave) => chave !== CACHE).map((chave) => caches.delete(chave))))
      .then(() => self.clients.claim()),
  );
});

self.addEventListener("fetch", (evento) => {
  if (evento.request.mode === "navigate") {
    evento.respondWith(fetch(evento.request).catch(() => caches.match("/offline")));
  }
});
