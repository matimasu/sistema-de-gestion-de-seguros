/** Ventana de alerta de vencimiento, en días. Igual a la que ya usa EstadisticaService (backend) para admin. */
const DIAS_ALERTA_VENCIMIENTO = 30;

export function diasParaVencer(fechaFin) {
  if (!fechaFin) return null;
  const hoy = new Date();
  hoy.setHours(0, 0, 0, 0);
  const fin = new Date(`${fechaFin}T00:00:00`);
  if (Number.isNaN(fin.getTime())) return null;
  return Math.round((fin - hoy) / (1000 * 60 * 60 * 24));
}

/**
 * Devuelve una alerta de vigencia para la póliza (vencida, o por vencer dentro de los
 * próximos 30 días), o null si no aplica. No se calcula en el backend: se reusa el mismo
 * dato (`fechaFin`) que ya trae `GET /api/polizas/cliente/{id}` sin agregar un endpoint nuevo.
 */
export function alertaVigencia(poliza) {
  const dias = diasParaVencer(poliza.fechaFin);
  if (dias === null) return null;
  if (dias < 0) return { tone: 'brick', mensaje: 'Vencida' };
  if (dias === 0) return { tone: 'brick', mensaje: 'Vence hoy' };
  if (dias <= DIAS_ALERTA_VENCIMIENTO) return { tone: 'amber', mensaje: `Vence en ${dias} día${dias === 1 ? '' : 's'}` };
  return null;
}
