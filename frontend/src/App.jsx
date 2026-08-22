import { lazy, Suspense } from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import ProtectedRoute from './routes/ProtectedRoute';
import AppLayout from './layout/AppLayout';
import ClienteLayout from './layout/ClienteLayout';
import Login from './pages/Login';
import { Loading } from './components/ui';
import DashboardEmpleado from './pages/dashboard/DashboardEmpleado';
import Bandeja from './pages/bandeja/Bandeja';
import FormularioDetalle from './pages/bandeja/FormularioDetalle';
import Clientes from './pages/clientes/Clientes';
import ClienteDetalle from './pages/clientes/ClienteDetalle';
import Polizas from './pages/polizas/Polizas';
import PolizaDetalle from './pages/polizas/PolizaDetalle';
import Empleados from './pages/empleados/Empleados';
import Auditoria from './pages/auditoria/Auditoria';
import Dashboard from './pages/cliente/Dashboard';
import MisPolizas from './pages/cliente/MisPolizas';
import NuevaDenuncia from './pages/cliente/NuevaDenuncia';
import MisDenuncias from './pages/cliente/MisDenuncias';
import DenunciaDetalle from './pages/cliente/DenunciaDetalle';
import MiCuenta from './pages/cliente/MiCuenta';

// Estadisticas carga recharts + exceljs (~1.3MB); se separa del bundle principal para no
// penalizar a Cliente/Empleado, que nunca la visitan (solo Admin la usa).
const Estadisticas = lazy(() => import('./pages/estadisticas/Estadisticas'));

function Home() {
  const { user } = useAuth();
  if (user?.rol === 'CLIENTE') return <Navigate to="/panel-cliente" replace />;
  return <Navigate to="/dashboard" replace />;
}

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>
          <Route path="/login" element={<Login />} />

          {/* Panel del Cliente: ver/descargar pólizas, enviar y consultar denuncias, cambiar clave */}
          <Route
            path="/panel-cliente"
            element={
              <ProtectedRoute>
                <ClienteLayout />
              </ProtectedRoute>
            }
          >
            <Route index element={<Dashboard />} />
            <Route path="polizas" element={<MisPolizas />} />
            <Route path="nueva-denuncia" element={<NuevaDenuncia />} />
            <Route path="denuncias" element={<MisDenuncias />} />
            <Route path="denuncias/:id" element={<DenunciaDetalle />} />
            <Route path="cuenta" element={<MiCuenta />} />
          </Route>

          {/* Módulo Empleado/Admin */}
          <Route
            element={
              <ProtectedRoute staffOnly>
                <AppLayout />
              </ProtectedRoute>
            }
          >
            <Route path="/dashboard" element={<DashboardEmpleado />} />
            <Route path="/bandeja" element={<Bandeja />} />
            <Route path="/bandeja/:id" element={<FormularioDetalle />} />
            <Route path="/clientes" element={<Clientes />} />
            <Route path="/clientes/:id" element={<ClienteDetalle />} />
            <Route path="/polizas" element={<Polizas />} />
            <Route path="/polizas/:id" element={<PolizaDetalle />} />
            <Route
              path="/estadisticas"
              element={
                <ProtectedRoute adminOnly>
                  <Suspense fallback={<Loading label="Cargando estadísticas" />}>
                    <Estadisticas />
                  </Suspense>
                </ProtectedRoute>
              }
            />
            <Route
              path="/empleados"
              element={
                <ProtectedRoute adminOnly>
                  <Empleados />
                </ProtectedRoute>
              }
            />
            <Route
              path="/auditoria"
              element={
                <ProtectedRoute adminOnly>
                  <Auditoria />
                </ProtectedRoute>
              }
            />
          </Route>

          <Route
            path="/"
            element={
              <ProtectedRoute>
                <Home />
              </ProtectedRoute>
            }
          />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  );
}
