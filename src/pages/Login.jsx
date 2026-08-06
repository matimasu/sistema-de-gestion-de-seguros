import { useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { apiErrorMessage } from '../api/client';

export default function Login() {
  const { login, loading } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    try {
      const session = await login(email, password);
      const dest =
        location.state?.from?.pathname ||
        (session.user.rol === 'CLIENTE' ? '/panel-cliente' : '/bandeja');
      navigate(dest, { replace: true });
    } catch (err) {
      setError(apiErrorMessage(err, 'Email o contraseña inválidos'));
    }
  }

  return (
    <div className="auth-screen">
      <form className="auth-card" onSubmit={handleSubmit}>
        <span className="auth-eyebrow">Productora de seguros</span>
        <h1>Ingresar al expediente</h1>

        {error && <div className="auth-error">{error}</div>}

        <div className="field" style={{ marginBottom: 14 }}>
          <label htmlFor="email">Email</label>
          <input
            id="email"
            type="email"
            required
            autoFocus
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            placeholder="empleado@productora.com"
          />
        </div>

        <div className="field" style={{ marginBottom: 20 }}>
          <label htmlFor="password">Contraseña</label>
          <input
            id="password"
            type="password"
            required
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            placeholder="••••••••"
          />
        </div>

        <button className="btn btn-primary" type="submit" disabled={loading} style={{ width: '100%' }}>
          {loading ? 'Ingresando…' : 'Ingresar'}
        </button>
      </form>
    </div>
  );
}
