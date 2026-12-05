import { describe, expect, it } from 'vitest';
import { ROLES, etiqueta, ESTADOS, puedeCambiarEstado, puedeComentar, puedeGestionar } from './permisos.js';

const superAdmin = { id: 1, rol: ROLES.SUPER_ADMIN, areaId: null };
const adminA = { id: 2, rol: ROLES.ADMIN_AREA, areaId: 10 };
const empleadoA = { id: 3, rol: ROLES.EMPLEADO, areaId: 10 };
const ticketA = { id: 100, areaId: 10, creadorId: 2, asignadoId: 3 };
const ticketB = { id: 101, areaId: 20, creadorId: 9, asignadoId: null };

describe('puedeGestionar', () => {
  it('el super administrador gestiona cualquier ticket', () => {
    expect(puedeGestionar(superAdmin, ticketB)).toBe(true);
  });

  it('el administrador de área solo gestiona tickets de su área', () => {
    expect(puedeGestionar(adminA, ticketA)).toBe(true);
    expect(puedeGestionar(adminA, ticketB)).toBe(false);
  });

  it('el empleado nunca gestiona, solo cambia el estado de lo asignado', () => {
    expect(puedeGestionar(empleadoA, ticketA)).toBe(false);
  });

  it('sin usuario o sin ticket no concede permisos', () => {
    expect(puedeGestionar(null, ticketA)).toBe(false);
    expect(puedeGestionar(superAdmin, null)).toBe(false);
  });
});

describe('puedeCambiarEstado', () => {
  it('el empleado puede cambiar el estado de su ticket asignado', () => {
    expect(puedeCambiarEstado(empleadoA, ticketA)).toBe(true);
  });

  it('el empleado no puede cambiar el estado de un ticket que no le asignaron', () => {
    const sinAsignar = { ...ticketA, asignadoId: 77 };
    expect(puedeCambiarEstado(empleadoA, sinAsignar)).toBe(false);
  });
});

describe('puedeComentar', () => {
  it('el creador del ticket puede comentar aunque no esté asignado', () => {
    const creadoPorEmpleado = { ...ticketB, creadorId: 3, areaId: 10 };
    expect(puedeComentar(empleadoA, creadoPorEmpleado)).toBe(true);
  });

  it('un empleado sin relación con el ticket no puede comentar', () => {
    expect(puedeComentar(empleadoA, ticketB)).toBe(false);
  });
});

describe('etiqueta', () => {
  it('devuelve el texto del catálogo y, si no existe, el valor original', () => {
    expect(etiqueta(ESTADOS, 'EN_PROCESO')).toBe('En proceso');
    expect(etiqueta(ESTADOS, 'DESCONOCIDO')).toBe('DESCONOCIDO');
  });
});
