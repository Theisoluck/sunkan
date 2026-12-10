// Prefijo de la API. Con el proxy de Sunkan en /api-1/ se configura VITE_API_BASE=/api-1.
const BASE = import.meta.env.VITE_API_BASE || '/api';

// Error con el código HTTP y los errores por campo que envía el backend.
export class ErrorApi extends Error {
  constructor(status, mensaje, errores) {
    super(mensaje);
    this.name = 'ErrorApi';
    this.status = status;
    this.errores = errores;
  }
}

// Mensaje por defecto cuando el backend no envía uno.
function mensajePorEstado(status) {
  if (status === 401) return 'Tu sesión expiró. Inicia sesión de nuevo.';
  if (status === 403) return 'No tienes permiso para realizar esta acción.';
  if (status === 404) return 'No se encontró el recurso solicitado.';
  return 'Ocurrió un error. Intenta de nuevo.';
}

// Hace la petición HTTP. credentials: 'same-origin' envía la cookie de sesión. Los errores se convierten en ErrorApi.
async function peticion(metodo, ruta, cuerpo) {
  let respuesta;
  try {
    respuesta = await fetch(BASE + ruta, {
      method: metodo,
      credentials: 'same-origin',
      headers: cuerpo !== undefined ? { 'Content-Type': 'application/json' } : undefined,
      body: cuerpo !== undefined ? JSON.stringify(cuerpo) : undefined,
    });
  } catch {
    throw new ErrorApi(0, 'No hay conexión con el servidor. Revisa tu red e intenta de nuevo.');
  }

  if (respuesta.status === 204) {
    return null;
  }
  const datos = await respuesta.json().catch(() => ({}));
  if (!respuesta.ok) {
    throw new ErrorApi(respuesta.status, datos.detail || mensajePorEstado(respuesta.status), datos.errores);
  }
  return datos;
}

// Atajos que usan las páginas: api.get('/tickets'), api.post('/tickets', datos), etc.
export const api = {
  get: (ruta) => peticion('GET', ruta),
  post: (ruta, cuerpo) => peticion('POST', ruta, cuerpo ?? {}),
  put: (ruta, cuerpo) => peticion('PUT', ruta, cuerpo),
  delete: (ruta) => peticion('DELETE', ruta),
};
