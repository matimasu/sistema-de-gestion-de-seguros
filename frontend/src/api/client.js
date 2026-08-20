import axios from 'axios';

export const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';
const SESSION_KEY = 'siniestros_session';

export function getSession() {
  try {
    const raw = localStorage.getItem(SESSION_KEY);
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

export function setSession(session) {
  if (session) {
    localStorage.setItem(SESSION_KEY, JSON.stringify(session));
  } else {
    localStorage.removeItem(SESSION_KEY);
  }
}

const api = axios.create({ baseURL: API_URL });

api.interceptors.request.use((config) => {
  const session = getSession();
  if (session?.accessToken) {
    config.headers.Authorization = `Bearer ${session.accessToken}`;
  }
  return config;
});

let refreshing = null;

api.interceptors.response.use(
  (res) => res,
  async (error) => {
    const original = error.config;
    const status = error.response?.status;
    const isAuthCall = original?.url?.includes('/api/auth/');

    if (status === 401 && !original._retry && !isAuthCall) {
      original._retry = true;
      const session = getSession();
      if (!session?.refreshToken) {
        setSession(null);
        redirectToLogin();
        return Promise.reject(error);
      }
      try {
        refreshing =
          refreshing ||
          axios.post(`${API_URL}/api/auth/refresh`, { refreshToken: session.refreshToken });
        const { data } = await refreshing;
        refreshing = null;
        const updated = { ...session, accessToken: data.accessToken, refreshToken: data.refreshToken };
        setSession(updated);
        original.headers.Authorization = `Bearer ${data.accessToken}`;
        return api(original);
      } catch (refreshError) {
        refreshing = null;
        setSession(null);
        redirectToLogin();
        return Promise.reject(refreshError);
      }
    }

    return Promise.reject(error);
  }
);

function redirectToLogin() {
  if (window.location.pathname !== '/login') {
    window.location.href = '/login';
  }
}

/** Extrae un mensaje legible de un error de axios (usa el JSON del GlobalExceptionHandler). */
export function apiErrorMessage(error, fallback = 'Ocurrió un error inesperado') {
  const data = error?.response?.data;
  if (data?.errores) {
    return Object.values(data.errores).join(' · ');
  }
  if (data?.message) return data.message;
  if (error?.message) return error.message;
  return fallback;
}

export default api;
