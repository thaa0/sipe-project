import react from "@vitejs/plugin-react";
import path from "node:path";
import { defineConfig } from "vitest/config";

export default defineConfig({
  plugins: [react()],
  resolve: {
    alias: {
      "@": path.resolve(import.meta.dirname, "src"),
      // "server-only" só bloqueia import no bundle do navegador; nos testes vira módulo vazio.
      "server-only": path.resolve(import.meta.dirname, "testes/server-only-vazio.ts"),
    },
  },
  test: {
    environment: "jsdom",
    setupFiles: ["./testes/setup.ts"],
    include: ["src/**/*.test.{ts,tsx}"],
    css: { modules: { classNameStrategy: "non-scoped" } },
  },
});
