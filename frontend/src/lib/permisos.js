// Reglas de visibilidad y edición en la interfaz. El servidor vuelve a validar cada acción.

export const ROLES = Object.freeze({
  SUPER_ADMIN: 'SUPER_ADMIN',
  ADMIN_AREA: 'ADMIN_AREA',
  EMPLEADO: 'EMPLEADO',
});

export const ETIQUETA_ROL = Object.freeze({
  SUPER_ADMIN: 'Super administrador',
  ADMIN_AREA: 'Administrador de área',
  EMPLEADO: 'Empleado',
});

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

export function etiqueta(lista, valor) {
  return lista.find((item) => item.valor === valor)?.texto ?? valor;
}

export function puedeGestionar(usuario, ticket) {
  if (!usuario || !ticket) return false;
  if (usuario.rol === ROLES.SUPER_ADMIN) return true;
  return usuario.rol === ROLES.ADMIN_AREA && usuario.areaId === ticket.areaId;
}

export function puedeCambiarEstado(usuario, ticket) {
  if (puedeGestionar(usuario, ticket)) return true;
  return usuario?.rol === ROLES.EMPLEADO && ticket?.asignadoId === usuario.id && ticket?.estado !== 'CERRADO';
}

export function puedeCerrar(usuario, ticket) {
  return puedeGestionar(usuario, ticket);
}

export function puedeComentar(usuario, ticket) {
  if (!usuario || !ticket) return false;
  if (puedeGestionar(usuario, ticket)) return true;
  return usuario.rol === ROLES.EMPLEADO && ticket.asignadoId === usuario.id;
}

export function puedeCrearTicket(usuario) {
  return usuario?.rol === ROLES.SUPER_ADMIN || usuario?.rol === ROLES.ADMIN_AREA;
}
