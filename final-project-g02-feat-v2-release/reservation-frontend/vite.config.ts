import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Legge la variabile d'ambiente NODE_ENV o VITE_ENV
const isDocker = process.env.VITE_ENV === 'docker';

export default defineConfig(() => {
  if (!isDocker) {
    // CONFIG PER DOCKER
    return {
      plugins: [react()],
      server: {
        proxy: {
          '/api': {
            target: 'http://localhost:8083',
            changeOrigin: true,
            secure: false,
            configure: (proxy) => {
              proxy.on('proxyReq', (_proxyReq, req) => {
                console.log('🔄 PROXY REQUEST:', req.method, req.url);
                console.log('📋 Headers:', req.headers);
              });
              proxy.on('proxyRes', (proxyRes, req) => {
                console.log('✅ PROXY RESPONSE:', proxyRes.statusCode, req.url);
              });
              proxy.on('error', (err, req) => {
                console.log('❌ PROXY ERROR:', err.message, req.url);
              });
            }
          },
          '/me': {
            target: 'http://localhost:8083',
            changeOrigin: true,
            secure: false,
          },
        }
      },
      build: {
        emptyOutDir: true,
        outDir: 'build',
      }
    };
  } else {
    // CONFIG PER LOCALE
    return {
      plugins: [react()],
      build: {
        emptyOutDir: true,
        outDir: 'build',
      }
    };
  }
});
