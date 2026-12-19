import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// In dev, proxy the API to the backend so the browser sees a single origin.
// This keeps the refresh-token cookie first-party (SameSite=Lax) during development.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      "/api": {
        target: process.env.VITE_API_TARGET ?? "http://localhost:8080",
        changeOrigin: true,
      },
    },
  },
});
