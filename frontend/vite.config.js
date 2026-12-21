import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  build: { license: { fileName: 'third-party-licenses.md' } },
  server: { proxy: { '/api': 'http://localhost:8080', '/v3': 'http://localhost:8080' } }
})
