import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { initials } from '../utils/format';

const NAV_ITEMS = [
  { to: '/panel-cliente', label: 'Mis pólizas', icon: '📄', end: true },
  { to: '/panel-cliente/nueva-denuncia', label: 'Enviar denuncia', icon: '📝' },
  { to: '/panel-cliente/denuncias', label: 'Mis denuncias', icon: '📬' },
  { to: '/panel-cliente/cuenta', label: 'Mi cuenta', icon: '🔒' },
];

/** Layout del "panel del cliente": ver/descargar pólizas, enviar y ver sus denuncias, cambiar clave. */
export default function ClienteLayout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  function handleLogout() {
    logout();
    navigate('/login', { replace: true });
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="sidebar-brand">
          <span className="tag">Productora de seguros</span>
          <span className="name">Expediente</span>
        </div>

        <nav className="sidebar-nav">
          {NAV_ITEMS.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.end}
              className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}
            >
              <span>{item.icon}</span>
              {item.label}
            </NavLink>
          ))}
        </nav>

        <div className="sidebar-footer">
          <div className="sidebar-user">
            <div className="avatar">{initials(user?.nombreCompleto || user?.email)}</div>
            <div className="who">
              <div className="email">{user?.nombreCompleto || user?.email}</div>
              <div className="rol">Cliente</div>
            </div>
          </div>
          <button className="logout-btn" onClick={handleLogout}>
            Cerrar sesión
          </button>
        </div>
      </aside>

      <div className="main">
        <div className="topbar">
          <span className="breadcrumb">Sistema de gestión de siniestros</span>
        </div>
        <div className="content">
          <Outlet />
        </div>
      </div>
    </div>
  );
}
