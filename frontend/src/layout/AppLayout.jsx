import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { ROLES } from '../utils/constants';
import { initials } from '../utils/format';
import { Icon } from '../components/ui';

const NAV_ITEMS = [
  { to: '/dashboard', label: 'Inicio', icon: Icon.Home, end: true },
  { to: '/bandeja', label: 'Bandeja de siniestros', icon: Icon.Inbox },
  { to: '/clientes', label: 'Clientes', icon: Icon.Folder },
  { to: '/polizas', label: 'Pólizas', icon: Icon.FileText },
  { to: '/estadisticas', label: 'Estadísticas', icon: Icon.BarChart, adminOnly: true },
  { to: '/empleados', label: 'Empleados', icon: Icon.Users, adminOnly: true },
  { to: '/auditoria', label: 'Auditoría', icon: Icon.Lock, adminOnly: true },
];

export default function AppLayout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  function handleLogout() {
    logout();
    navigate('/login', { replace: true });
  }

  const visibleItems = NAV_ITEMS.filter((item) => !item.adminOnly || user?.rol === 'ADMINISTRADOR');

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
          {visibleItems.map((item) =>
            item.soon ? (
              <span key={item.to} className="sidebar-link disabled">
                <span className="nav-icon">
                  <item.icon />
                </span>
                {item.label}
                <span className="soon">Próx.</span>
              </span>
            ) : (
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
            )
          )}
        </nav>

        <div className="sidebar-footer">
          <div className="sidebar-user">
            <div className="avatar">{initials(user?.nombreCompleto || user?.email)}</div>
            <div className="who">
              <div className="email">{user?.nombreCompleto || user?.email}</div>
              <div className="rol">{ROLES[user?.rol] || user?.rol}</div>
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
