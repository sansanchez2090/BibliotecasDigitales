import { useCallback, useRef, useState } from 'react'
import { aErrorApi, type ErrorApi } from '../api'

export type ResultadoMutacion<R> = { ok: true; valor: R } | { ok: false; error: ErrorApi }

export interface Mutacion<A extends unknown[], R> {
  ejecutar: (...argumentos: A) => Promise<ResultadoMutacion<R>>
  enCurso: boolean
}

/** Envuelve una escritura (POST/DELETE): evita envíos dobles y devuelve el error ya tipado. */
export function useMutacion<A extends unknown[], R>(operacion: (...argumentos: A) => Promise<R>): Mutacion<A, R> {
  const [enCurso, setEnCurso] = useState(false)
  const enCursoRef = useRef(false)

  const ejecutar = useCallback(
    async (...argumentos: A): Promise<ResultadoMutacion<R>> => {
      if (enCursoRef.current) return { ok: false, error: aErrorApi(new Error('Operación en curso')) }
      enCursoRef.current = true
      setEnCurso(true)
      try {
        return { ok: true, valor: await operacion(...argumentos) }
      } catch (error) {
        return { ok: false, error: aErrorApi(error) }
      } finally {
        enCursoRef.current = false
        setEnCurso(false)
      }
    },
    [operacion],
  )

  return { ejecutar, enCurso }
}
