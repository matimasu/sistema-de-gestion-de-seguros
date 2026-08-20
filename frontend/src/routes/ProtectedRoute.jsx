import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

/** Protege rutas por sesión y, opcionalmente, por rol (staff = ADMINISTRADOR/EMPLEADO). */
export default function ProtectedRoute({ children, staffOnly = false, adminOnly = false }) {
  const { isAuthenticated, user } = useAuth();
  const location = useLocation();

  if (!isAuthenticated) {
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  if (staffOnly && user?.rol === 'CLIENTE') {
    return <Navigate to="/panel-cliente" replace />;
  }

  if (adminOnly && user?.rol !== 'ADMINISTRADOR') {
    return <Navigate to="/bandeja" replace />;
  }

  return children;
}
