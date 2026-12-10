// Detalle de un ticket: estado, prioridad, asignación, comentarios y eliminación según los permisos del usuario.
import { useCallback, useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { api } from '../lib/api.js';
import {
  ESTADOS,
  PRIORIDADES,
  etiqueta,
  puedeCambiarEstado,
  puedeCerrar,
  puedeComentar,
  puedeGestionar,
} from '../lib/permisos.js';
import { useSesion } from '../lib/sesion.jsx';

export default function TicketDetalle() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { usuario } = useSesion();
  const [ticket, setTicket] = useState(null);
  const [empleados, setEmpleados] = useState([]);
  const [error, setError] = useState('');
  const [mensaje, setMensaje] = useState('');
  const [comentario, setComentario] = useState('');

  // Trae el ticket con sus comentarios.
  const cargar = useCallback(async () => {
    try {
      setTicket(await api.get(`/tickets/${id}`));
    } catch (err) {
      setError(err.message);
    }
  }, [id]);

  useEffect(() => {
    cargar();
  }, [cargar]);

  // Quien gestiona el ticket necesita la lista de empleados del área para asignarlo.
  const areaDelTicket = ticket?.areaId;
  useEffect(() => {
    if (!ticket || !puedeGestionar(usuario, ticket)) return;
    api
      .get(`/usuarios/empleados?areaId=${areaDelTicket}`)
      .then(setEmpleados)
      .catch(() => setEmpleados([]));
  }, [ticket, areaDelTicket, usuario]);

  // Envía solo los campos que cambiaron. El backend responde con el ticket actualizado.
  async function actualizar(cambios) {
    setError('');
    setMensaje('');
    try {
      setTicket(await api.put(`/tickets/${id}`, cambios));
      setMensaje('Cambios guardados.');
    } catch (err) {
      setError(err.message);
    }
  }

  // Publica un comentario y recarga el ticket.
  async function comentar(evento) {
    evento.preventDefault();
    setError('');
    try {
      await api.post(`/tickets/${id}/comentarios`, { texto: comentario });
      setComentario('');
      await cargar();
    } catch (err) {
      setError(err.message);
    }
  }

  // Pide confirmación antes de borrar.
  async function eliminar() {
    if (!window.confirm('¿Eliminar este ticket? Esta acción no se puede deshacer.')) return;
    try {
      await api.delete(`/tickets/${id}`);
      navigate('/', { replace: true });
    } catch (err) {
      setError(err.message);
    }
  }

  // Mientras carga, o si hubo error, solo se muestra el enlace de regreso.
  if (!ticket) {
    return (
      <section>
        <Link to="/" className="enlace-volver">Volver a tickets</Link>
        {error ? <p className="error" role="alert">{error}</p> : <p className="texto-suave">Cargando...</p>}
      </section>
    );
  }

  const gestiona = puedeGestionar(usuario, ticket);
  const cambiaEstado = puedeCambiarEstado(usuario, ticket);

  return (
    <section className="detalle">
      <Link to="/" className="enlace-volver">Volver a tickets</Link>
      <h1>{ticket.titulo}</h1>
      <p className="texto-suave">
        Área: {ticket.areaNombre} · Creado por {ticket.creadorNombre}
      </p>

      {error && <p className="error" role="alert">{error}</p>}
      {mensaje && <p className="exito" role="status">{mensaje}</p>}

      <div className="tarjeta">
        <p className="descripcion">{ticket.descripcion || 'Sin descripción.'}</p>

        <div className="fila">
          <label className="campo">
            <span>Estado</span>
            <select
              value={ticket.estado}
              disabled={!cambiaEstado}
              onChange={(e) => actualizar({ estado: e.target.value })}
            >
              {/* La opción Cerrado solo aparece para quien puede cerrar, o si el ticket ya está cerrado. */}
              {ESTADOS.filter((e) => e.valor !== 'CERRADO' || puedeCerrar(usuario, ticket) || ticket.estado === 'CERRADO').map((e) => (
                <option key={e.valor} value={e.valor}>{e.texto}</option>
              ))}
            </select>
          </label>

          {/* Prioridad y asignación solo para quien gestiona el ticket. */}
          {gestiona && (
            <>
              <label className="campo">
                <span>Prioridad</span>
                <select
                  value={ticket.prioridad}
                  onChange={(e) => actualizar({ prioridad: e.target.value })}
                >
                  {PRIORIDADES.map((p) => (
                    <option key={p.valor} value={p.valor}>{p.texto}</option>
                  ))}
                </select>
              </label>

              <label className="campo">
                <span>Asignado a</span>
                <select
                  value={ticket.asignadoId ?? ''}
                  onChange={(e) => actualizar({ asignadoId: Number(e.target.value) })}
                >
                  <option value="" disabled>
                    {empleados.length ? 'Selecciona un empleado' : 'Sin empleados disponibles'}
                  </option>
                  {empleados.map((emp) => (
                    <option key={emp.id} value={emp.id}>{emp.nombre}</option>
                  ))}
                </select>
              </label>
            </>
          )}
        </div>

        <p className="texto-suave">
          Estado actual: {etiqueta(ESTADOS, ticket.estado)} · Prioridad: {etiqueta(PRIORIDADES, ticket.prioridad)}
          {ticket.asignadoNombre ? ` · Asignado a ${ticket.asignadoNombre}` : ' · Sin asignar'}
        </p>

        {gestiona && (
          <div className="acciones">
            {ticket.asignadoId && (
              <button type="button" className="boton secundario" onClick={() => actualizar({ desasignar: true })}>
                Quitar asignación
              </button>
            )}
            <button type="button" className="boton peligro" onClick={eliminar}>
              Eliminar ticket
            </button>
          </div>
        )}
      </div>

      <h2>Comentarios</h2>
      <ul className="comentarios">
        {ticket.comentarios.length === 0 && <li className="texto-suave">Aún no hay comentarios.</li>}
        {ticket.comentarios.map((c) => (
          <li key={c.id} className="tarjeta comentario">
            <strong>{c.autorNombre}</strong>
            <small className="texto-suave">{new Date(c.creadoEn).toLocaleString('es-MX')}</small>
            <p>{c.texto}</p>
          </li>
        ))}
      </ul>

      {/* El formulario de comentario solo aparece si el usuario puede comentar. */}
      {puedeComentar(usuario, ticket) && (
        <form className="tarjeta formulario" onSubmit={comentar}>
          <label className="campo">
            <span>Nuevo comentario</span>
            <textarea
              required
              maxLength={1000}
              rows={3}
              value={comentario}
              onChange={(e) => setComentario(e.target.value)}
            />
          </label>
          <div className="acciones">
            <button type="submit" className="boton">Publicar comentario</button>
          </div>
        </form>
      )}
    </section>
  );
}
