import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Cấu hình Vite: React plugin + cổng dev cố định 5173 (khớp CORS backend)
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    host: true,
    open: false,
  },
})
