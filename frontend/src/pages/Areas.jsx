// Página de áreas (solo super administrador): crear, editar, activar y desactivar.
import { useEffect, useState } from 'react';
import { api } from '../lib/api.js';

const NUEVA_VACIA = { nombre: '', descripcion: '' };

export default function Areas() {
  const [areas, setAreas] = useState([]);
  const [nueva, setNueva] = useState(NUEVA_VACIA);
  const [editandoId, setEditandoId] = useState(null);
  const [edicion, setEdicion] = useState(NUEVA_VACIA);
  const [error, setError] = useState('');

  // Trae la lista de áreas del backend.
  async function cargar() {
    try {
      setAreas(await api.get('/areas'));
    } catch (err) {
      setError(err.message);
    }
  }

  useEffect(() => {
    cargar();
  }, []);

  // Envía el formulario de nueva área y recarga la lista.
  async function crear(evento) {
    evento.preventDefault();
    setError('');
    try {
      await api.post('/areas', nueva);
      setNueva(NUEVA_VACIA);
      await cargar();
    } catch (err) {
      setError(err.message);
    }
  }

  // Convierte la fila en campos editables.
  function empezarEdicion(area) {
    setEditandoId(area.id);
    setEdicion({ nombre: area.nombre, descripcion: area.descripcion ?? '' });
  }

  // Guarda los cambios. También activa o desactiva enviando el valor contrario.
  async function guardarEdicion(area, activo) {
    setError('');
    try {
      await api.put(`/areas/${area.id}`, { ...edicion, activo });
      setEditandoId(null);
      await cargar();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <section>
      <h1>Áreas</h1>
      {error && <p className="error" role="alert">{error}</p>}

      <form className="tarjeta formulario" onSubmit={crear}>
        <h2>Nueva área</h2>
        <div className="fila">
          <label className="campo">
            <span>Nombre</span>
            <input
              required
              maxLength={80}
              value={nueva.nombre}
              onChange={(e) => setNueva({ ...nueva, nombre: e.target.value })}
            />
          </label>
          <label className="campo">
            <span>Descripción</span>
            <input
              maxLength={255}
              value={nueva.descripcion}
              onChange={(e) => setNueva({ ...nueva, descripcion: e.target.value })}
            />
          </label>
        </div>
        <div className="acciones">
          <button type="submit" className="boton">Agregar área</button>
        </div>
      </form>

      <div className="tabla-contenedor">
        <table className="tabla">
          <thead>
            <tr>
              <th scope="col">Nombre</th>
              <th scope="col">Descripción</th>
              <th scope="col">Estado</th>
              <th scope="col"><span className="sr-only">Acciones</span></th>
            </tr>
          </thead>
          <tbody>
            {/* Cada fila se muestra en modo lectura o en modo edición. */}
            {areas.map((area) =>
              editandoId === area.id ? (
                <tr key={area.id}>
                  <td>
                    <label className="sr-only" htmlFor={`area-nombre-${area.id}`}>Nombre</label>
                    <input
                      id={`area-nombre-${area.id}`}
                      maxLength={80}
                      value={edicion.nombre}
                      onChange={(e) => setEdicion({ ...edicion, nombre: e.target.value })}
                    />
                  </td>
                  <td>
                    <label className="sr-only" htmlFor={`area-desc-${area.id}`}>Descripción</label>
                    <input
                      id={`area-desc-${area.id}`}
                      maxLength={255}
                      value={edicion.descripcion}
                      onChange={(e) => setEdicion({ ...edicion, descripcion: e.target.value })}
                    />
                  </td>
                  <td>{area.activo ? 'Activa' : 'Inactiva'}</td>
                  <td className="acciones">
                    <button type="button" className="boton" onClick={() => guardarEdicion(area, area.activo)}>
                      Guardar
                    </button>
                    <button type="button" className="boton secundario" onClick={() => setEditandoId(null)}>
                      Cancelar
                    </button>
                  </td>
                </tr>
              ) : (
                <tr key={area.id}>
                  <td>{area.nombre}</td>
                  <td>{area.descripcion || '-'}</td>
                  <td>{area.activo ? 'Activa' : 'Inactiva'}</td>
                  <td className="acciones">
                    <button type="button" className="boton secundario" onClick={() => empezarEdicion(area)}>
                      Editar
                    </button>
                    <button
                      type="button"
                      className="boton secundario"
                      onClick={() => guardarEdicion(area, !area.activo)}
                    >
                      {area.activo ? 'Desactivar' : 'Activar'}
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
