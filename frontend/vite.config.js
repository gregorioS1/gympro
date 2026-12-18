import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// Ρυθμίσεις του Vite (dev server και build).
// Η θύρα 5173 είναι αυτή που επιτρέψαμε στο CORS του backend (SecurityConfig).
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    strictPort: true,
  },
});
