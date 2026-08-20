export function formatDate(isoDate) {
  if (!isoDate) return '—';
  const [y, m, d] = isoDate.split('-');
  if (!y || !m || !d) return isoDate;
  return `${d}/${m}/${y}`;
}

export function formatDateTime(isoDateTime) {
  if (!isoDateTime) return '—';
  const date = new Date(isoDateTime);
  if (Number.isNaN(date.getTime())) return isoDateTime;
  return date.toLocaleString('es-AR', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
}

export function formatTime(isoTime) {
  if (!isoTime) return '—';
  return isoTime.slice(0, 5);
}

export function formatBool(value) {
  if (value === null || value === undefined) return '—';
  return value ? 'Sí' : 'No';
}

export function formatText(value) {
  if (value === null || value === undefined || value === '') return '—';
  return value;
}

export function initials(text) {
  if (!text) return '?';
  const parts = text.trim().split(/\s+/);
  const chars = parts.slice(0, 2).map((p) => p[0]?.toUpperCase() || '');
  return chars.join('') || text[0]?.toUpperCase() || '?';
}
