// Pruebas unitarias (Vitest) de las reglas de permisos de la interfaz. Corren con npm test y en Jenkins.
import { describe, expect, it } from 'vitest';
import { ROLES, etiqueta, ESTADOS, puedeCambiarEstado, puedeCerrar, puedeComentar, puedeCrearTicket, puedeGestionar } from './permisos.js';

// Datos de ejemplo: área 10 con su administrador y un empleado, y un ticket de otra área (20).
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
  it('el empleado puede comentar los tickets asignados a él', () => {
    expect(puedeComentar(empleadoA, ticketA)).toBe(true);
  });

  it('el creador que no está asignado ya no puede comentar', () => {
    const creadoPorEmpleado = { ...ticketB, creadorId: 3, asignadoId: null, areaId: 10 };
    expect(puedeComentar(empleadoA, creadoPorEmpleado)).toBe(false);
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

describe('reglas del flujo', () => {
  it('solo el administrador de área y el superadmin cierran tickets', () => {
    expect(puedeCerrar(adminA, ticketA)).toBe(true);
    expect(puedeCerrar(empleadoA, ticketA)).toBe(false);
  });

  it('solo el administrador de área crea tickets', () => {
    expect(puedeCrearTicket(empleadoA)).toBe(false);
    expect(puedeCrearTicket(adminA)).toBe(true);
    expect(puedeCrearTicket(superAdmin)).toBe(false);
  });
});
