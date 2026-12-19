import { useCallback, useEffect, useMemo, useRef, useState, type ReactNode } from 'react'
import { useLocation, useNavigate } from 'react-router'
import { aErrorApi, api, type RespuestaSesion } from '../../api'
import { borrarToken, guardarToken, leerToken, registrarAlNoAutenticado } from '../../api/token'
import { conVolver, rutas } from '../../utils/rutas'
import { ContextoSesion, type EstadoSesion } from './contextoSesion'

export function ProveedorSesion({ children }: { children: ReactNode }) {
  const [estado, setEstado] = useState<EstadoSesion>(() =>
    leerToken() ? { tipo: 'verificando' } : { tipo: 'anonima' },
  )
  const navegar = useNavigate()
  const ubicacion = useLocation()
  const rutaActual = `${ubicacion.pathname}${ubicacion.search}`
  const rutaActualRef = useRef(rutaActual)
  // Mientras se valida el token guardado, un NO_AUTENTICADO solo descarta la sesión (sin redirigir).
  const verificandoRef = useRef(estado.tipo === 'verificando')

  useEffect(() => {
    rutaActualRef.current = rutaActual
  })

  // Al cargar la app con un token guardado, se valida con GET /api/auth/me.
  useEffect(() => {
    if (!leerToken()) return
    const control = new AbortController()
    api
      .obtenerUsuarioActual(control.signal)
      .then(
        (usuario) => setEstado({ tipo: 'autenticada', usuario }),
        (error: unknown) => {
          if (control.signal.aborted) return
          // Solo un token rechazado cierra la sesión. Si el backend no respondió (o falló), el token
          // se conserva para la próxima carga; mientras tanto se navega como visitante.
          if (aErrorApi(error).codigo === 'NO_AUTENTICADO') borrarToken()
          setEstado({ tipo: 'anonima' })
        },
      )
      .finally(() => {
        if (!control.signal.aborted) verificandoRef.current = false
      })
    return () => control.abort()
  }, [])

  // Ante NO_AUTENTICADO en cualquier llamada: cerrar sesión y llevar al login, volviendo luego aquí.
  useEffect(() => {
    registrarAlNoAutenticado(() => {
      borrarToken()
      setEstado({ tipo: 'anonima' })
      const actual = rutaActualRef.current
      if (!verificandoRef.current && !actual.startsWith(rutas.login)) {
        navegar(conVolver(rutas.login, actual), { state: { sesionExpirada: true } })
      }
    })
    return () => registrarAlNoAutenticado(null)
  }, [navegar])

  const iniciar = useCallback((respuesta: RespuestaSesion) => {
    guardarToken(respuesta.token)
    setEstado({ tipo: 'autenticada', usuario: respuesta.usuario })
  }, [])

  const cerrar = useCallback(() => {
    borrarToken()
    setEstado({ tipo: 'anonima' })
  }, [])

  const valor = useMemo(() => ({ estado, iniciar, cerrar }), [estado, iniciar, cerrar])
  return <ContextoSesion value={valor}>{children}</ContextoSesion>
}
