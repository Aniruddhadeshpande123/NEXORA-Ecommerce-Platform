// vite.config.js
// Vite is the tool that runs our React app in development (npm run dev)
// and builds the final optimized files for production (npm run build).
import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  // The React plugin lets Vite understand JSX (HTML-like syntax inside JavaScript).
  plugins: [react()],
  server: {
    port: 5173, // open http://localhost:5173 in your browser
  },
});
