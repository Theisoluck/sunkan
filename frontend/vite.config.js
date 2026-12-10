import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// VITE_BASE_PATH: ruta pública de la app detrás del proxy, por ejemplo /front-1/
const base = process.env.VITE_BASE_PATH || '/';

export default defineConfig({
  base,
  plugins: [react()],
  // Configuración de Vitest (npm test).
  test: {
    environment: 'node',
  },
});
