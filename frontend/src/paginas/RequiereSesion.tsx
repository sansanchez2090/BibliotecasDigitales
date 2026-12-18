import { Navigate, Outlet, useLocation } from 'react-router'
import { EstadoCarga } from '../componentes/Estados'
import { useSesion } from '../hooks/sesion/useSesion'
import { conVolver, rutas } from '../utils/rutas'

/** Rutas que requieren sesión: sin ella, lleva al login y vuelve aquí después. */
export function RequiereSesion() {
  const { estado } = useSesion()
  const { pathname, search } = useLocation()

  if (estado.tipo === 'verificando') return <EstadoCarga texto="Verificando tu sesión…" />
  if (estado.tipo === 'anonima') return <Navigate to={conVolver(rutas.login, `${pathname}${search}`)} replace />
  return <Outlet />
}
