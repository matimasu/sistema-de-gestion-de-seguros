import { createContext, useContext, useEffect, useState, useCallback } from 'react';
import { getSession, setSession } from '../api/client';
import { login as apiLogin } from '../api/auth';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [session, setSessionState] = useState(() => getSession());
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    // Mantiene sincronizado el contexto si otra pestaña cierra sesión.
    function onStorage(e) {
      if (e.key === 'siniestros_session') {
        setSessionState(getSession());
      }
    }
    window.addEventListener('storage', onStorage);
    return () => window.removeEventListener('storage', onStorage);
  }, []);

  const login = useCallback(async (email, password) => {
    setLoading(true);
    try {
      const data = await apiLogin(email, password);
      const next = {
        accessToken: data.accessToken,
        refreshToken: data.refreshToken,
        user: {
          id: data.userId,
          email: data.email,
          rol: data.rol,
          nombreCompleto: data.nombreCompleto,
        },
      };
      setSession(next);
      setSessionState(next);
      return next;
    } finally {
      setLoading(false);
    }
  }, []);

  const logout = useCallback(() => {
    setSession(null);
    setSessionState(null);
  }, []);

  const value = {
    user: session?.user || null,
    isAuthenticated: !!session?.accessToken,
    loading,
    login,
    logout,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth debe usarse dentro de <AuthProvider>');
  return ctx;
}
