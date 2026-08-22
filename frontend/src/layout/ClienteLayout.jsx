import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { initials } from '../utils/format';
import { Icon } from '../components/ui';

const NAV_ITEMS = [
  { to: '/panel-cliente', label: 'Inicio', icon: Icon.Home, end: true },
  { to: '/panel-cliente/polizas', label: 'Mis pólizas', icon: Icon.FileText },
  { to: '/panel-cliente/nueva-denuncia', label: 'Enviar denuncia', icon: Icon.Send },
  { to: '/panel-cliente/denuncias', label: 'Mis denuncias', icon: Icon.ClipboardList },
  { to: '/panel-cliente/cuenta', label: 'Mi cuenta', icon: Icon.Lock },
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
          <div className="brand-mark" aria-hidden="true">MA</div>
          <div>
            <span className="tag">Mariela Alegre</span>
            <span className="name">Portal Web</span>
          </div>
        </div>

        <nav className="sidebar-nav">
          {NAV_ITEMS.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.end}
              className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}
            >
              <span className="nav-icon">
                <item.icon />
              </span>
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
