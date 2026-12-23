import react from '@vitejs/plugin-react'
import { defineConfig } from 'vitest/config'

const API_URL = process.env.API_URL ?? 'http://localhost:8080'

export default defineConfig({
  plugins: [react()],
  server: {
    // No computador, o Vite repassa estes endereços para a API. Online, as telas e a API têm o mesmo endereço
    proxy: {
      '/users': API_URL,
      '/me': API_URL,
    },
  },
  test: {
    environment: 'jsdom',
    setupFiles: './src/setupTests.ts',
  },
})
