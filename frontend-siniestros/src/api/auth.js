import api from './client';

export function login(email, password) {
  return api.post('/api/auth/login', { email, password }).then((r) => r.data);
}

export function cambiarPassword(passwordActual, passwordNueva) {
  return api.put('/api/auth/me/password', { passwordActual, passwordNueva });
}
