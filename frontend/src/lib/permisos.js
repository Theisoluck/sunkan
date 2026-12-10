// Reglas de visibilidad y edición en la interfaz. El servidor vuelve a validar cada acción.

// Mismos roles que el enum Rol del backend.
export const ROLES = Object.freeze({
  SUPER_ADMIN: 'SUPER_ADMIN',
  ADMIN_AREA: 'ADMIN_AREA',
  EMPLEADO: 'EMPLEADO',
});

// Texto que ve el usuario para cada rol.
export const ETIQUETA_ROL = Object.freeze({
  SUPER_ADMIN: 'Super administrador',
  ADMIN_AREA: 'Administrador de área',
  EMPLEADO: 'Empleado',
});

// Catálogos para los select de estado y prioridad.
export const ESTADOS = Object.freeze([
  { valor: 'ABIERTO', texto: 'Abierto' },
  { valor: 'EN_PROCESO', texto: 'En proceso' },
  { valor: 'CERRADO', texto: 'Cerrado' },
]);

export const PRIORIDADES = Object.freeze([
  { valor: 'BAJA', texto: 'Baja' },
  { valor: 'MEDIA', texto: 'Media' },
  { valor: 'ALTA', texto: 'Alta' },
]);

// Texto visible de un valor del catálogo. Si no existe, devuelve el valor tal cual.
export function etiqueta(lista, valor) {
  return lista.find((item) => item.valor === valor)?.texto ?? valor;
}

// Editar, asignar y eliminar: super administrador o administrador del área del ticket.
export function puedeGestionar(usuario, ticket) {
  if (!usuario || !ticket) return false;
  if (usuario.rol === ROLES.SUPER_ADMIN) return true;
  return usuario.rol === ROLES.ADMIN_AREA && usuario.areaId === ticket.areaId;
}

// Cambiar estado: quien gestiona, o el empleado asignado mientras el ticket no esté cerrado.
export function puedeCambiarEstado(usuario, ticket) {
  if (puedeGestionar(usuario, ticket)) return true;
  return usuario?.rol === ROLES.EMPLEADO && ticket?.asignadoId === usuario.id && ticket?.estado !== 'CERRADO';
}

// Cerrar o reabrir: solo quien gestiona.
export function puedeCerrar(usuario, ticket) {
  return puedeGestionar(usuario, ticket);
}

// Comentar: quien gestiona o el empleado asignado.
export function puedeComentar(usuario, ticket) {
  if (!usuario || !ticket) return false;
  if (puedeGestionar(usuario, ticket)) return true;
  return usuario.rol === ROLES.EMPLEADO && ticket.asignadoId === usuario.id;
}

// Crear tickets: solo el administrador de área.
export function puedeCrearTicket(usuario) {
  return usuario?.rol === ROLES.ADMIN_AREA;
}
