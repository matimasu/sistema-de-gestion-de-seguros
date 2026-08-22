import { test, expect } from '@playwright/test';

/**
 * E2E de humo (Fase 7): recorre el golden path en un navegador real headless, algo que en el
 * resto del proyecto solo pudo verificarse via curl. Crea su propio cliente/poliza de prueba
 * contra el backend real antes de correr, y los desactiva/borra al terminar.
 */
const API_URL = 'http://localhost:8080';
const RUN_ID = Date.now();
const CLIENTE_EMAIL = `e2e-${RUN_ID}@test.com`;
const CLIENTE_PASSWORD = 'E2eTest123!';
// El DNI tiene constraint unique en la base y el cliente de prueba solo se desactiva (soft
// delete) al terminar, no se borra la fila — si quedara fijo, la segunda corrida chocaria
// contra el DNI que dejo la primera.
const CLIENTE_DNI = String(RUN_ID).slice(-8);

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
      dni: CLIENTE_DNI,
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

test('la bandeja tiene las 4 pestañas por estado operativo, ademas de las de lectura', async ({ page }) => {
  await page.goto('/login');
  await page.getByLabel('Email').fill('admin@productora.com');
  await page.getByLabel('Contraseña').fill('Admin1234!');
  await page.getByRole('button', { name: 'Ingresar' }).click();
  await expect(page).toHaveURL(/dashboard/);

  await page.goto('/bandeja');
  await expect(page.getByRole('button', { name: 'Principal' })).toBeVisible();
  await expect(page.getByRole('button', { name: 'Leídos' })).toBeVisible();
  await expect(page.getByRole('button', { name: 'A revisión' })).toBeVisible();
  await expect(page.getByRole('button', { name: 'En análisis' })).toBeVisible();
  await expect(page.getByRole('button', { name: 'Información solicitada' })).toBeVisible();
  await expect(page.getByRole('button', { name: 'Rechazados' })).toBeVisible();
  await expect(page.getByRole('button', { name: 'Resueltos' })).toBeVisible();

  // En "Principal" (por lectura) el filtro de estado operativo sigue disponible.
  const filtroEstadoOperativo = page.locator('.field', { hasText: 'Estado operativo' });
  await expect(filtroEstadoOperativo).toBeVisible();

  // En una pestaña por estado operativo, ese filtro queda oculto porque ya lo fija la pestaña.
  await page.getByRole('button', { name: 'Resueltos' }).click();
  await expect(page).toHaveURL(/vista=RESUELTO/);
  await expect(filtroEstadoOperativo).toHaveCount(0);
});

test('un cliente sin sesion es redirigido al login al intentar entrar a la bandeja de staff', async ({ page }) => {
  await page.goto('/bandeja');
  await expect(page).toHaveURL(/login/);
});
