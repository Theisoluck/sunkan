// Pantalla de inicio de sesión.
import { useState } from 'react';
import { Navigate, useNavigate } from 'react-router-dom';
import { useSesion } from '../lib/sesion.jsx';

export default function Login() {
  const { usuario, iniciar } = useSesion();
  const navigate = useNavigate();
  const [correo, setCorreo] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [enviando, setEnviando] = useState(false);

  // Si ya hay sesión, no tiene caso mostrar el login.
  if (usuario) {
    return <Navigate to="/" replace />;
  }

  // Envía correo y contraseña. Si el backend los rechaza, muestra su mensaje.
  async function enviar(evento) {
    evento.preventDefault();
    setError('');
    setEnviando(true);
    try {
      await iniciar(correo, password);
      navigate('/', { replace: true });
    } catch (err) {
      setError(err.message);
    } finally {
      setEnviando(false);
    }
  }

  return (
    <main className="acceso">
      <form className="tarjeta acceso-form" onSubmit={enviar} noValidate={false}>
        <h1>Sunkan</h1>
        <p className="texto-suave">Gestión de tickets por áreas</p>

        <label className="campo">
          <span>Correo</span>
          <input
            type="email"
            autoComplete="username"
            required
            maxLength={160}
            value={correo}
            onChange={(e) => setCorreo(e.target.value)}
          />
        </label>

        <label className="campo">
          <span>Contraseña</span>
          <input
            type="password"
            autoComplete="current-password"
            required
            maxLength={72}
            value={password}
            onChange={(e) => setPassword(e.target.value)}
          />
        </label>

        {error && <p className="error" role="alert">{error}</p>}

        <button type="submit" className="boton" disabled={enviando}>
          {enviando ? 'Entrando...' : 'Iniciar sesión'}
        </button>
      </form>
    </main>
  );
}
