import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'
import process from 'node:process'

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    strictPort: true,
    proxy: {
      '/api': process.env.WMS_API_PROXY_TARGET || 'http://localhost:8080',
    },
  },
  test: {
    exclude: ['e2e/**', 'node_modules/**', 'dist/**'],
    environment: 'jsdom',
    setupFiles: './src/test/setup.js',
  },
})
