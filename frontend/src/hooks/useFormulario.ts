import { useCallback, useState } from 'react'
import { mensajeDeCampo } from '../utils/validaciones'

type Validador = (valor: string) => string | undefined

/**
 * Estado y validación de un formulario de texto:
 * - valida al salir de un campo que se editó (blur) y limpia el error en cuanto se corrige;
 * - al enviar valida todo y devuelve el primer campo con error para moverle el foco;
 * - incorpora los errores por campo que devuelve el backend (VALIDACION → campos).
 */
export function useFormulario<C extends string>(validadores: Record<C, Validador>) {
  const campos = Object.keys(validadores) as C[]
  const [valores, setValores] = useState(() => Object.fromEntries(campos.map((c) => [c, ''])) as Record<C, string>)
  const [errores, setErrores] = useState<Partial<Record<C, string>>>({})
  const [editados, setEditados] = useState<Partial<Record<C, boolean>>>({})

  const cambiar = useCallback(
    (campo: C, valor: string) => {
      setValores((v) => ({ ...v, [campo]: valor }))
      setEditados((e) => ({ ...e, [campo]: true }))
      // Mientras escribe solo se quitan errores, nunca se agregan.
      setErrores((e) => (e[campo] && !validadores[campo](valor) ? { ...e, [campo]: undefined } : e))
    },
    [validadores],
  )

  const salir = useCallback(
    (campo: C) => {
      if (!editados[campo]) return
      setErrores((e) => ({ ...e, [campo]: validadores[campo](valores[campo]) }))
    },
    [editados, validadores, valores],
  )

  /** Valida todo; devuelve el primer campo con error (o null si está bien). */
  const validarTodo = useCallback((): C | null => {
    const nuevos = Object.fromEntries(campos.map((c) => [c, validadores[c](valores[c])])) as Partial<Record<C, string>>
    setErrores(nuevos)
    return campos.find((c) => nuevos[c]) ?? null
  }, [campos, validadores, valores])

  /** Errores por campo del backend; devuelve el primero que corresponde a un campo del formulario. */
  const aplicarErroresServidor = useCallback(
    (delServidor: Readonly<Record<string, string>>): C | null => {
      const propios = campos.filter((c) => delServidor[c])
      setErrores((e) => ({
        ...e,
        ...Object.fromEntries(propios.map((c) => [c, mensajeDeCampo(delServidor[c] ?? '')])),
      }))
      return propios[0] ?? null
    },
    [campos],
  )

  return { valores, errores, cambiar, salir, validarTodo, aplicarErroresServidor }
}
