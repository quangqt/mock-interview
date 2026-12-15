import { defineConfig, loadEnv } from 'vite';
import react from '@vitejs/plugin-react';

const DEFAULT_BACKEND_URL = 'http://localhost:8081';

// Dev server proxies /api to the Quarkus backend so no CORS setup is needed in development.
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, '.', '');
  return {
    plugins: [react()],
    server: {
      port: 5173,
      proxy: {
        '/api': { target: env.VITE_BACKEND_URL || DEFAULT_BACKEND_URL, changeOrigin: true },
      },
    },
  };
});
