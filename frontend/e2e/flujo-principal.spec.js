import { test, expect } from '@playwright/test';

/**
 * E2E de humo (Fase 7): recorre el golden path en un navegador real headless, algo que en el
 * resto del proyecto solo pudo verificarse via curl. Crea su propio cliente/poliza de prueba
 * contra el backend real antes de correr, y los desactiva/borra al terminar.
 */
const API_URL = 'http://localhost:8080';
const CLIENTE_EMAIL = `e2e-${Date.now()}@test.com`;
const CLIENTE_PASSWORD = 'E2eTest123!';

let clienteId;
let adminToken;

test.beforeAll(async ({ request }) => {
  const loginRes = await request.post(`${API_URL}/api/auth/login`, {
    data: { email: 'admin@productora.com', password: 'Admin1234!' },
  });
  ({ accessToken: adminToken } = await loginRes.json());

  const clienteRes = await request.post(`${API_URL}/api/clientes`, {
    headers: { Authorization: `Bearer ${adminToken}` },
    data: {
      email: CLIENTE_EMAIL,
      password: CLIENTE_PASSWORD,
      tipoCliente: 'PERSONA',
      nombre: 'E2E',
      apellido: 'Test',
      dni: '22222222',
    },
  });
  const cliente = await clienteRes.json();
  clienteId = cliente.id;

  await request.post(`${API_URL}/api/polizas`, {
    headers: { Authorization: `Bearer ${adminToken}` },
    data: {
      clienteId,
      numeroPoliza: `E2E-${Date.now()}`,
      tipoPoliza: 'INCENDIO',
      fechaInicio: '2026-01-01',
      fechaFin: '2027-01-01',
    },
  });
});

test.afterAll(async ({ request }) => {
  if (clienteId && adminToken) {
    await request.delete(`${API_URL}/api/clientes/${clienteId}`, {
      headers: { Authorization: `Bearer ${adminToken}` },
    });
  }
});

test('el cliente inicia sesion y ve su dashboard con la poliza cargada', async ({ page }) => {
  await page.goto('/login');
  await page.getByLabel('Email').fill(CLIENTE_EMAIL);
  await page.getByLabel('Contraseña').fill(CLIENTE_PASSWORD);
  await page.getByRole('button', { name: 'Ingresar' }).click();

  await expect(page).toHaveURL(/panel-cliente/);
  await expect(page.getByText('Pólizas vigentes')).toBeVisible();

  await page.getByRole('link', { name: 'Mis pólizas' }).click();
  await expect(page.getByText('INCENDIO', { exact: false }).first()).toBeVisible();
});

test('el staff inicia sesion, cae en el dashboard y navega a la bandeja con filtros', async ({ page }) => {
  await page.goto('/login');
  await page.getByLabel('Email').fill('admin@productora.com');
  await page.getByLabel('Contraseña').fill('Admin1234!');
  await page.getByRole('button', { name: 'Ingresar' }).click();

  await expect(page).toHaveURL(/dashboard/);
  await expect(page.getByRole('heading', { name: 'Panel' })).toBeVisible();

  await page.getByRole('link', { name: 'Bandeja de siniestros' }).click();
  await expect(page).toHaveURL(/bandeja/);
  await expect(page.getByRole('heading', { name: 'Bandeja de siniestros' })).toBeVisible();
  await expect(page.getByPlaceholder('Buscar por nombre…')).toBeVisible();
});

test('un cliente sin sesion es redirigido al login al intentar entrar a la bandeja de staff', async ({ page }) => {
  await page.goto('/bandeja');
  await expect(page).toHaveURL(/login/);
});
