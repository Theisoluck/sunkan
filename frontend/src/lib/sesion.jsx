// Contexto de sesión: guarda el usuario actual y lo comparte con toda la aplicación.
import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { api } from './api.js';

const SesionContext = createContext(null);

export function SesionProvider({ children }) {
  const [usuario, setUsuario] = useState(null);
  const [cargando, setCargando] = useState(true);

  // Al abrir la app pregunta al backend si ya hay sesión (la cookie viaja sola).
  useEffect(() => {
    api
      .get('/auth/me')
      .then(setUsuario)
      .catch(() => setUsuario(null))
      .finally(() => setCargando(false));
  }, []);

  // Inicia sesión. El backend responde con el usuario y deja la cookie.
  const iniciar = useCallback(async (correo, password) => {
    const datos = await api.post('/auth/login', { correo, password });
    setUsuario(datos);
    return datos;
  }, []);

  // Cierra sesión y limpia el usuario aunque falle la petición.
  const cerrar = useCallback(async () => {
    try {
      await api.post('/auth/logout');
    } finally {
      setUsuario(null);
    }
  }, []);

  // useMemo evita redibujar a todos los componentes si la sesión no cambió.
  const valor = useMemo(
    () => ({ usuario, cargando, iniciar, cerrar }),
    [usuario, cargando, iniciar, cerrar],
  );

  return <SesionContext.Provider value={valor}>{children}</SesionContext.Provider>;
}

// Hook para leer la sesión desde cualquier componente.
export function useSesion() {
  const contexto = useContext(SesionContext);
  if (!contexto) {
    throw new Error('useSesion debe usarse dentro de SesionProvider');
  }
  return contexto;
}
