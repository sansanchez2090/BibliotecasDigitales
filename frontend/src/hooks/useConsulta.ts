import { useCallback, useEffect, useRef, useState } from 'react'
import { aErrorApi, type ErrorApi } from '../api'

interface Resultado<T> {
  clave: string
  datos?: T
  error?: ErrorApi
}

export interface Consulta<T> {
  /** Datos de la consulta vigente; undefined mientras carga o si falló. */
  datos: T | undefined
  /** Últimos datos recibidos, aunque se esté recargando (para no vaciar la pantalla al refrescar). */
  ultimosDatos: T | undefined
  error: ErrorApi | undefined
  cargando: boolean
  recargar: () => void
}

/**
 * Ejecuta una lectura cada vez que cambia `clave` (null = no consultar) y expone
 * los estados de carga, error y datos. Cancela la petición anterior si la clave cambia.
 */
export function useConsulta<T>(clave: string | null, cargar: (senal: AbortSignal) => Promise<T>): Consulta<T> {
  const [resultado, setResultado] = useState<Resultado<T> | null>(null)
  const [version, setVersion] = useState(0)
  const cargarRef = useRef(cargar)

  useEffect(() => {
    cargarRef.current = cargar
  })

  const claveVigente = clave === null ? null : `${clave}#${version}`

  useEffect(() => {
    if (claveVigente === null) return
    const control = new AbortController()
    cargarRef.current(control.signal).then(
      (datos) => {
        if (!control.signal.aborted) setResultado({ clave: claveVigente, datos })
      },
      (error: unknown) => {
        if (!control.signal.aborted) setResultado({ clave: claveVigente, error: aErrorApi(error) })
      },
    )
    return () => control.abort()
  }, [claveVigente])

  const recargar = useCallback(() => setVersion((v) => v + 1), [])
  const vigente = resultado?.clave === claveVigente ? resultado : null

  return {
    datos: vigente?.datos,
    ultimosDatos: resultado?.datos,
    error: vigente?.error,
    cargando: claveVigente !== null && vigente === null,
    recargar,
  }
}
