import { useState } from 'react';
import { cambiarPassword } from '../../api/auth';
import { apiErrorMessage } from '../../api/client';
import { useAuth } from '../../context/AuthContext';
import { Button, Field } from '../../components/ui';

export default function MiCuenta() {
  const { user } = useAuth();
  const [passwordActual, setPasswordActual] = useState('');
  const [passwordNueva, setPasswordNueva] = useState('');
  const [passwordRepetida, setPasswordRepetida] = useState('');
  const [guardando, setGuardando] = useState(false);
  const [error, setError] = useState('');
  const [ok, setOk] = useState(false);

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setOk(false);
    if (passwordNueva !== passwordRepetida) {
      setError('La nueva contraseña y su repetición no coinciden');
      return;
    }
    setGuardando(true);
    try {
      await cambiarPassword(passwordActual, passwordNueva);
      setOk(true);
      setPasswordActual('');
      setPasswordNueva('');
      setPasswordRepetida('');
    } catch (err) {
      setError(apiErrorMessage(err, 'No se pudo cambiar la contraseña'));
    } finally {
      setGuardando(false);
    }
  }

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Mi cuenta</h1>
          <p className="sub">{user?.email}</p>
        </div>
      </div>

      <form className="card card-pad" style={{ maxWidth: 420 }} onSubmit={handleSubmit}>
        <div className="section-label" style={{ marginTop: 0 }}>Cambiar contraseña</div>

        {error && <div className="banner-error">{error}</div>}
        {ok && <div className="banner-info">Contraseña actualizada correctamente.</div>}

        <div style={{ display: 'grid', gap: 14 }}>
          <Field label="Contraseña actual">
            <input
              type="password"
              required
              value={passwordActual}
              onChange={(e) => setPasswordActual(e.target.value)}
            />
          </Field>
          <Field label="Contraseña nueva" hint="Mínimo 8 caracteres">
            <input
              type="password"
              required
              minLength={8}
              value={passwordNueva}
              onChange={(e) => setPasswordNueva(e.target.value)}
            />
          </Field>
          <Field label="Repetir contraseña nueva">
            <input
              type="password"
              required
              minLength={8}
              value={passwordRepetida}
              onChange={(e) => setPasswordRepetida(e.target.value)}
            />
          </Field>
        </div>

        <div style={{ marginTop: 18, display: 'flex', justifyContent: 'flex-end' }}>
          <Button type="submit" tone="primary" disabled={guardando}>
            {guardando ? 'Guardando…' : 'Actualizar contraseña'}
          </Button>
        </div>
      </form>
    </div>
  );
}
