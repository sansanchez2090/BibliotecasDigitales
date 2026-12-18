import { createContext } from 'react'
import type { RespuestaSesion, Usuario } from '../../api'

export type EstadoSesion =
  | { tipo: 'verificando' }
  | { tipo: 'anonima' }
  | { tipo: 'autenticada'; usuario: Usuario }

export interface ValorSesion {
  estado: EstadoSesion
  /** Guarda el token y el usuario tras el registro o el login. */
  iniciar: (respuesta: RespuestaSesion) => void
  /** Descarta el token (no hay endpoint de logout). */
  cerrar: () => void
}

export const ContextoSesion = createContext<ValorSesion | null>(null)
