import { useContext } from 'react'
import { api } from '../../api'
import { useMutacion } from '../useMutacion'
import { ContextoSesion, type ValorSesion } from './contextoSesion'

export function useSesion(): ValorSesion {
  const valor = useContext(ContextoSesion)
  if (!valor) throw new Error('useSesion debe usarse dentro de <ProveedorSesion>')
  return valor
}

/** POST /api/auth/login */
export function useIniciarSesion() {
  return useMutacion(api.iniciarSesion)
}

/** POST /api/auth/registro */
export function useRegistro() {
  return useMutacion(api.registrar)
}
