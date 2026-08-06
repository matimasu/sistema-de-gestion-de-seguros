import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { ROLES } from '../utils/constants';
import { initials } from '../utils/format';

const NAV_ITEMS = [
  { to: '/bandeja', label: 'Bandeja de siniestros', icon: '📥' },
  { to: '/clientes', label: 'Clientes', icon: '🗂️' },
  { to: '/polizas', label: 'Pólizas', icon: '📄' },
  { to: '/estadisticas', label: 'Estadísticas', icon: '📊', adminOnly: true },
  { to: '/empleados', label: 'Empleados', icon: '🧑‍💼', adminOnly: true },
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
          <span className="tag">Productora de seguros</span>
          <span className="name">Expediente</span>
        </div>

        <nav className="sidebar-nav">
          {visibleItems.map((item) =>
            item.soon ? (
              <span key={item.to} className="sidebar-link disabled">
                <span>{item.icon}</span>
                {item.label}
                <span className="soon">Próx.</span>
              </span>
            ) : (
              <NavLink
                key={item.to}
                to={item.to}
                className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}
              >
                <span>{item.icon}</span>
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
