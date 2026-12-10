// Raíz de la aplicación: define las rutas y cuáles exigen sesión o un rol.
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import Layout from './components/Layout.jsx';
import Areas from './pages/Areas.jsx';
import Login from './pages/Login.jsx';
import TicketDetalle from './pages/TicketDetalle.jsx';
import Tickets from './pages/Tickets.jsx';
import Usuarios from './pages/Usuarios.jsx';
import { SesionProvider, useSesion } from './lib/sesion.jsx';
import { ROLES } from './lib/permisos.js';

// Con base /front-1/ el router trabaja con rutas relativas a esa carpeta.
const BASENAME = import.meta.env.BASE_URL.replace(/\/$/, '') || '/';

// Protege una página: sin sesión manda al login y sin el rol requerido manda al inicio.
function Protegida({ roles, children }) {
  const { usuario, cargando } = useSesion();
  if (cargando) {
    return <p className="estado-carga">Cargando...</p>;
  }
  if (!usuario) {
    return <Navigate to="/login" replace />;
  }
  if (roles && !roles.includes(usuario.rol)) {
    return <Navigate to="/" replace />;
  }
  return children;
}

// Mapa de rutas. Las páginas dentro de Layout comparten la cabecera y el menú.
export default function App() {
  return (
    <BrowserRouter basename={BASENAME}>
      <SesionProvider>
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route
            element={
              <Protegida>
                <Layout />
              </Protegida>
            }
          >
            <Route index element={<Tickets />} />
            <Route path="tickets/:id" element={<TicketDetalle />} />
            <Route
              path="areas"
              element={
                <Protegida roles={[ROLES.SUPER_ADMIN]}>
                  <Areas />
                </Protegida>
              }
            />
            <Route
              path="usuarios"
              element={
                <Protegida roles={[ROLES.SUPER_ADMIN]}>
                  <Usuarios />
                </Protegida>
              }
            />
          </Route>
          {/* Cualquier ruta desconocida regresa al inicio. */}
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </SesionProvider>
    </BrowserRouter>
  );
}
