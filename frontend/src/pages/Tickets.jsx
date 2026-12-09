import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../lib/api.js';
import { ESTADOS, PRIORIDADES, ROLES, etiqueta, puedeCrearTicket } from '../lib/permisos.js';
import { useSesion } from '../lib/sesion.jsx';

const FORMULARIO_VACIO = { titulo: '', descripcion: '', prioridad: 'MEDIA', areaId: '' };

export default function Tickets() {
  const { usuario } = useSesion();
  const [tickets, setTickets] = useState([]);
  const [areas, setAreas] = useState([]);
  const [filtroEstado, setFiltroEstado] = useState('');
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState('');
  const [mostrarFormulario, setMostrarFormulario] = useState(false);
  const [formulario, setFormulario] = useState(FORMULARIO_VACIO);
  const [guardando, setGuardando] = useState(false);

  const cargar = useCallback(async () => {
    setError('');
    try {
      const consulta = filtroEstado ? `?estado=${filtroEstado}` : '';
      setTickets(await api.get(`/tickets${consulta}`));
    } catch (err) {
      setError(err.message);
    } finally {
      setCargando(false);
    }
  }, [filtroEstado]);

  useEffect(() => {
    cargar();
  }, [cargar]);

  useEffect(() => {
    api.get('/areas').then((lista) => setAreas(lista.filter((a) => a.activo))).catch(() => {});
  }, []);

  async function crear(evento) {
    evento.preventDefault();
    setError('');
    setGuardando(true);
    const cuerpo = {
      titulo: formulario.titulo,
      descripcion: formulario.descripcion || null,
      prioridad: formulario.prioridad,
    };
    if (usuario.rol === ROLES.SUPER_ADMIN) {
      cuerpo.areaId = Number(formulario.areaId);
    }
    try {
      await api.post('/tickets', cuerpo);
      setFormulario(FORMULARIO_VACIO);
      setMostrarFormulario(false);
      await cargar();
    } catch (err) {
      setError(err.message);
    } finally {
      setGuardando(false);
    }
  }

  return (
    <section>
      <div className="encabezado-seccion">
        <h1>Tickets</h1>
        <div className="acciones">
          <label className="campo campo-compacto">
            <span>Estado</span>
            <select value={filtroEstado} onChange={(e) => setFiltroEstado(e.target.value)}>
              <option value="">Todos</option>
              {ESTADOS.map((e) => (
                <option key={e.valor} value={e.valor}>{e.texto}</option>
              ))}
            </select>
          </label>
          {puedeCrearTicket(usuario) && (
            <button type="button" className="boton" onClick={() => setMostrarFormulario((v) => !v)}>
              {mostrarFormulario ? 'Cerrar' : 'Nuevo ticket'}
            </button>
          )}
        </div>
      </div>

      {error && <p className="error" role="alert">{error}</p>}

      {mostrarFormulario && (
        <form className="tarjeta formulario" onSubmit={crear}>
          <label className="campo">
            <span>Título</span>
            <input
              required
              maxLength={150}
              value={formulario.titulo}
              onChange={(e) => setFormulario({ ...formulario, titulo: e.target.value })}
            />
          </label>
          <label className="campo">
            <span>Descripción</span>
            <textarea
              maxLength={2000}
              rows={3}
              value={formulario.descripcion}
              onChange={(e) => setFormulario({ ...formulario, descripcion: e.target.value })}
            />
          </label>
          <div className="fila">
            <label className="campo">
              <span>Prioridad</span>
              <select
                value={formulario.prioridad}
                onChange={(e) => setFormulario({ ...formulario, prioridad: e.target.value })}
              >
                {PRIORIDADES.map((p) => (
                  <option key={p.valor} value={p.valor}>{p.texto}</option>
                ))}
              </select>
            </label>
            {usuario.rol === ROLES.SUPER_ADMIN && (
              <label className="campo">
                <span>Área</span>
                <select
                  required
                  value={formulario.areaId}
                  onChange={(e) => setFormulario({ ...formulario, areaId: e.target.value })}
                >
                  <option value="">Selecciona un área</option>
                  {areas.map((a) => (
                    <option key={a.id} value={a.id}>{a.nombre}</option>
                  ))}
                </select>
              </label>
            )}
          </div>
          <div className="acciones">
            <button type="submit" className="boton" disabled={guardando}>
              {guardando ? 'Guardando...' : 'Crear ticket'}
            </button>
          </div>
        </form>
      )}

      {cargando && <p className="texto-suave">Cargando tickets...</p>}

      {!cargando && tickets.length === 0 && (
        <p className="texto-suave">No hay tickets para mostrar.</p>
      )}

      <ul className="lista-tickets">
        {tickets.map((t) => (
          <li key={t.id}>
            <Link to={`/tickets/${t.id}`} className="tarjeta ticket">
              <span className="ticket-titulo">{t.titulo}</span>
              <span className="ticket-meta">
                <span className={`etiqueta estado-${t.estado.toLowerCase()}`}>{etiqueta(ESTADOS, t.estado)}</span>
                <span className={`etiqueta prioridad-${t.prioridad.toLowerCase()}`}>{etiqueta(PRIORIDADES, t.prioridad)}</span>
                <span className="texto-suave">{t.areaNombre}</span>
                <span className="texto-suave">
                  {t.asignadoNombre ? `Asignado a ${t.asignadoNombre}` : 'Sin asignar'}
                </span>
              </span>
            </Link>
          </li>
        ))}
      </ul>
    </section>
  );
}
