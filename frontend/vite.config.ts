import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    // Forward API calls to the Spring Boot backend during development,
    // so the frontend can always call relative /api URLs.
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
