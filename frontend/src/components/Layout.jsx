import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { ETIQUETA_ROL, ROLES } from '../lib/permisos.js';
import { useSesion } from '../lib/sesion.jsx';

// Estructura común de las páginas con sesión: cabecera, menú según el rol y contenido.
export default function Layout() {
  const { usuario, cerrar } = useSesion();
  const navigate = useNavigate();

  // Cierra sesión en el servidor y regresa al login aunque la petición falle.
  async function salir() {
    await cerrar().catch(() => {});
    navigate('/login', { replace: true });
  }

  return (
    <div className="app">
      <header className="cabecera">
        <div className="marca">Sunkan</div>
        <nav className="menu" aria-label="Principal">
          <NavLink to="/" end>Tickets</NavLink>
          {/* Áreas y Usuarios solo aparecen para el super administrador. */}
          {usuario.rol === ROLES.SUPER_ADMIN && (
            <>
              <NavLink to="/areas">Áreas</NavLink>
              <NavLink to="/usuarios">Usuarios</NavLink>
            </>
          )}
        </nav>
        <div className="usuario">
          <span className="usuario-datos">
            <strong>{usuario.nombre}</strong>
            <small>
              {ETIQUETA_ROL[usuario.rol]}
              {usuario.areaNombre ? ` · ${usuario.areaNombre}` : ''}
            </small>
          </span>
          <button type="button" className="boton secundario" onClick={salir}>
            Salir
          </button>
        </div>
      </header>

      <main className="contenido">
        {/* Aquí se dibuja la página de la ruta actual. */}
        <Outlet />
      </main>
    </div>
  );
}
