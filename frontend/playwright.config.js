import { defineConfig } from '@playwright/test';

/**
 * E2E "de humo" (Fase 7 del informe): corre headless contra la app real (Vite dev server +
 * backend real + MySQL de dev), no contra mocks. El backend/MySQL deben estar corriendo antes
 * de `npx playwright test` (no se levantan automaticamente aca, a diferencia del frontend).
 */
export default defineConfig({
  testDir: './e2e',
  timeout: 30000,
  retries: 0,
  reporter: [['list']],
  use: {
    baseURL: 'http://localhost:5173',
    headless: true,
    trace: 'retain-on-failure',
  },
  webServer: {
    command: 'npm run dev',
    url: 'http://localhost:5173',
    reuseExistingServer: true,
    timeout: 30000,
  },
});
