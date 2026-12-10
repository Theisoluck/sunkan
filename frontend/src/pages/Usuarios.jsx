// Página de usuarios (solo super administrador): crear cuentas, editarlas y activarlas o desactivarlas.
import { useEffect, useState } from 'react';
import { api } from '../lib/api.js';
import { ETIQUETA_ROL, ROLES } from '../lib/permisos.js';

const NUEVO_VACIO = { nombre: '', correo: '', password: '', rol: ROLES.EMPLEADO, areaId: '' };

export default function Usuarios() {
  const [usuarios, setUsuarios] = useState([]);
  const [areas, setAreas] = useState([]);
  const [nuevo, setNuevo] = useState(NUEVO_VACIO);
  const [editandoId, setEditandoId] = useState(null);
  const [edicion, setEdicion] = useState(NUEVO_VACIO);
  const [error, setError] = useState('');

  // Trae usuarios y áreas al mismo tiempo.
  async function cargar() {
    try {
      const [lista, catalogoAreas] = await Promise.all([api.get('/usuarios'), api.get('/areas')]);
      setUsuarios(lista);
      setAreas(catalogoAreas);
    } catch (err) {
      setError(err.message);
    }
  }

  useEffect(() => {
    cargar();
  }, []);

  // Arma el JSON para el backend. El super administrador no lleva área y la contraseña solo se envía si se escribió.
  function cuerpoDesde(datos, incluirActivo) {
    const requiereArea = datos.rol !== ROLES.SUPER_ADMIN;
    return {
      nombre: datos.nombre,
      correo: datos.correo,
      rol: datos.rol,
      areaId: requiereArea && datos.areaId ? Number(datos.areaId) : null,
      ...(datos.password ? { password: datos.password } : {}),
      ...(incluirActivo ? { activo: datos.activo } : {}),
    };
  }

  // Crea la cuenta y limpia el formulario.
  async function crear(evento) {
    evento.preventDefault();
    setError('');
    try {
      await api.post('/usuarios', cuerpoDesde(nuevo, false));
      setNuevo(NUEVO_VACIO);
      await cargar();
    } catch (err) {
      setError(err.message);
    }
  }

  // Pasa la fila a modo edición. La contraseña empieza vacía: si no se escribe, no cambia.
  function empezarEdicion(u) {
    setEditandoId(u.id);
    setEdicion({
      nombre: u.nombre,
      correo: u.correo,
      password: '',
      rol: u.rol,
      areaId: u.areaId ?? '',
      activo: u.activo,
    });
  }

  // Guarda los cambios de la fila.
  async function guardarEdicion(id) {
    setError('');
    try {
      await api.put(`/usuarios/${id}`, cuerpoDesde(edicion, true));
      setEditandoId(null);
      await cargar();
    } catch (err) {
      setError(err.message);
    }
  }

  // Activa o desactiva la cuenta sin cambiar sus otros datos.
  async function cambiarActivo(u) {
    setError('');
    try {
      await api.put(`/usuarios/${u.id}`, {
        nombre: u.nombre,
        correo: u.correo,
        rol: u.rol,
        areaId: u.areaId ?? null,
        activo: !u.activo,
      });
      await cargar();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <section>
      <h1>Usuarios</h1>
      {error && <p className="error" role="alert">{error}</p>}

      <form className="tarjeta formulario" onSubmit={crear}>
        <h2>Nuevo usuario</h2>
        <div className="fila">
          <label className="campo">
            <span>Nombre</span>
            <input required maxLength={120} value={nuevo.nombre}
              onChange={(e) => setNuevo({ ...nuevo, nombre: e.target.value })} />
          </label>
          <label className="campo">
            <span>Correo</span>
            <input required type="email" maxLength={160} value={nuevo.correo}
              onChange={(e) => setNuevo({ ...nuevo, correo: e.target.value })} />
          </label>
          <label className="campo">
            <span>Contraseña inicial (mínimo 8)</span>
            <input required type="password" minLength={8} maxLength={72} autoComplete="new-password"
              value={nuevo.password}
              onChange={(e) => setNuevo({ ...nuevo, password: e.target.value })} />
          </label>
        </div>
        <div className="fila">
          <label className="campo">
            <span>Rol</span>
            <select value={nuevo.rol} onChange={(e) => setNuevo({ ...nuevo, rol: e.target.value })}>
              {Object.values(ROLES).map((r) => (
                <option key={r} value={r}>{ETIQUETA_ROL[r]}</option>
              ))}
            </select>
          </label>
          {/* El área solo se pide para administrador de área y empleado. */}
          {nuevo.rol !== ROLES.SUPER_ADMIN && (
            <label className="campo">
              <span>Área</span>
              <select required value={nuevo.areaId} onChange={(e) => setNuevo({ ...nuevo, areaId: e.target.value })}>
                <option value="">Selecciona un área</option>
                {areas.filter((a) => a.activo).map((a) => (
                  <option key={a.id} value={a.id}>{a.nombre}</option>
                ))}
              </select>
            </label>
          )}
        </div>
        <div className="acciones">
          <button type="submit" className="boton">Crear usuario</button>
        </div>
      </form>

      <div className="tabla-contenedor">
        <table className="tabla">
          <thead>
            <tr>
              <th scope="col">Nombre</th>
              <th scope="col">Correo</th>
              <th scope="col">Rol</th>
              <th scope="col">Área</th>
              <th scope="col">Estado</th>
              <th scope="col"><span className="sr-only">Acciones</span></th>
            </tr>
          </thead>
          <tbody>
            {usuarios.map((u) =>
              editandoId === u.id ? (
                <tr key={u.id}>
                  <td>
                    <label className="sr-only" htmlFor={`u-nombre-${u.id}`}>Nombre</label>
                    <input id={`u-nombre-${u.id}`} maxLength={120} value={edicion.nombre}
                      onChange={(e) => setEdicion({ ...edicion, nombre: e.target.value })} />
                  </td>
                  <td>
                    <label className="sr-only" htmlFor={`u-correo-${u.id}`}>Correo</label>
                    <input id={`u-correo-${u.id}`} type="email" maxLength={160} value={edicion.correo}
                      onChange={(e) => setEdicion({ ...edicion, correo: e.target.value })} />
                    <label className="sr-only" htmlFor={`u-pass-${u.id}`}>Nueva contraseña (opcional)</label>
                    <input id={`u-pass-${u.id}`} type="password" minLength={8} maxLength={72}
                      placeholder="Nueva contraseña (opcional)" autoComplete="new-password" value={edicion.password}
                      onChange={(e) => setEdicion({ ...edicion, password: e.target.value })} />
                  </td>
                  <td>
                    <label className="sr-only" htmlFor={`u-rol-${u.id}`}>Rol</label>
                    <select id={`u-rol-${u.id}`} value={edicion.rol}
                      onChange={(e) => setEdicion({ ...edicion, rol: e.target.value })}>
                      {Object.values(ROLES).map((r) => (
                        <option key={r} value={r}>{ETIQUETA_ROL[r]}</option>
                      ))}
                    </select>
                  </td>
                  <td>
                    <label className="sr-only" htmlFor={`u-area-${u.id}`}>Área</label>
                    <select id={`u-area-${u.id}`} value={edicion.areaId}
                      disabled={edicion.rol === ROLES.SUPER_ADMIN}
                      onChange={(e) => setEdicion({ ...edicion, areaId: e.target.value })}>
                      <option value="">Sin área</option>
                      {areas.filter((a) => a.activo).map((a) => (
                        <option key={a.id} value={a.id}>{a.nombre}</option>
                      ))}
                    </select>
                  </td>
                  <td>
                    <label className="sr-only" htmlFor={`u-activo-${u.id}`}>Activo</label>
                    <select id={`u-activo-${u.id}`} value={String(edicion.activo)}
                      onChange={(e) => setEdicion({ ...edicion, activo: e.target.value === 'true' })}>
                      <option value="true">Activo</option>
                      <option value="false">Inactivo</option>
                    </select>
                  </td>
                  <td className="acciones">
                    <button type="button" className="boton" onClick={() => guardarEdicion(u.id)}>Guardar</button>
                    <button type="button" className="boton secundario" onClick={() => setEditandoId(null)}>Cancelar</button>
                  </td>
                </tr>
              ) : (
                <tr key={u.id}>
                  <td>{u.nombre}</td>
                  <td>{u.correo}</td>
                  <td>{ETIQUETA_ROL[u.rol]}</td>
                  <td>{u.areaNombre || '-'}</td>
                  <td>{u.activo ? 'Activo' : 'Inactivo'}</td>
                  <td className="acciones">
                    <button type="button" className="boton secundario" onClick={() => empezarEdicion(u)}>Editar</button>
                    <button type="button" className="boton secundario" onClick={() => cambiarActivo(u)}>
                      {u.activo ? 'Desactivar' : 'Activar'}
                    </button>
                  </td>
                </tr>
              ),
            )}
          </tbody>
        </table>
      </div>
    </section>
  );
}
