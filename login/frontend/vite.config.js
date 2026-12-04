import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// dev server รันที่ :5173 แล้วส่งทุก request ที่ขึ้นต้นด้วย /api ไปให้ Spring Boot (:8080)
// เบราว์เซอร์จึงมองเป็น origin เดียวกัน -> cookie JSESSIONID ใช้ได้ ไม่ต้องตั้ง CORS
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: { "/api": "http://localhost:8080" },
  },
});
