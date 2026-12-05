import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { ETIQUETA_ROL, ROLES } from '../lib/permisos.js';
import { useSesion } from '../lib/sesion.jsx';

export default function Layout() {
  const { usuario, cerrar } = useSesion();
  const navigate = useNavigate();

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
        <Outlet />
      </main>
    </div>
  );
}
