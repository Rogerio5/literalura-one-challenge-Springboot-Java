import { defineConfig } from "vite";

const target = "http://127.0.0.1:8082";

const proxy = {
  "/api/v1": {
    target,
    changeOrigin: false
  },
  "/actuator/health": {
    target,
    changeOrigin: false
  },
  "/docs-console.html": {
    target,
    changeOrigin: false
  },
  "/docs-console.js": {
    target,
    changeOrigin: false
  },
  "/docs-console.css": {
    target,
    changeOrigin: false
  },
  "/swagger-ui": {
    target,
    changeOrigin: false
  },
  "/v3/api-docs": {
    target,
    changeOrigin: false
  }
};

export default defineConfig({
  base: "/",
  server: {
    host: "127.0.0.1",
    port: 5173,
    strictPort: true,
    proxy
  },
  preview: {
    host: "127.0.0.1",
    port: 4173,
    strictPort: true,
    proxy
  },
  build: {
    sourcemap: false
  },
  esbuild: {
    jsx: "automatic"
  }
});
