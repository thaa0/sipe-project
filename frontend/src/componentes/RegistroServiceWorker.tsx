"use client";

import { useEffect } from "react";

/**
 * Registra o service worker mínimo (app shell). A fila offline de inspeções é da SIPE-23.
 */
export function RegistroServiceWorker() {
  useEffect(() => {
    if (process.env.NODE_ENV === "production" && "serviceWorker" in navigator) {
      navigator.serviceWorker.register("/sw.js").catch(() => undefined);
    }
  }, []);
  return null;
}
