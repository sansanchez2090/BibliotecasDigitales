import { ErrorApi, MENSAJE_ERROR_GENERICO, esCuerpoError } from './errores'
import { avisarNoAutenticado, leerToken } from './token'

type Metodo = 'GET' | 'POST' | 'DELETE'

interface OpcionesPeticion {
  metodo?: Metodo
  cuerpo?: unknown
  senal?: AbortSignal
}

/** Si el backend no responde en este tiempo, la petición se da por fallida. */
const TIEMPO_MAXIMO_MS = 15_000

/**
 * Un 5xx sin el cuerpo de error del contrato no viene del backend sino de lo que está delante:
 * el proxy de Vite responde 500 vacío si el backend está apagado; una pasarela, 502/503/504.
 */
const esSinBackend = (estado: number) => estado >= 500

/**
 * Único punto por el que pasan las llamadas HTTP: agrega el token, serializa JSON
 * y convierte el formato de error del backend (codigo, mensaje, campos) en un ErrorApi.
 *
 * Mensajes: se muestra el `mensaje` del backend, salvo en ERROR_INTERNO y cuando el backend
 * no responde (sin conexión, tiempo agotado, un 5xx sin cuerpo del contrato o una respuesta fuera de él):
 * ahí se muestra un mensaje genérico.
 */
export async function pedir<T>(ruta: string, opciones: OpcionesPeticion = {}): Promise<T> {
  const { metodo = 'GET', cuerpo, senal } = opciones
  const cabeceras: Record<string, string> = { Accept: 'application/json' }
  if (cuerpo !== undefined) cabeceras['Content-Type'] = 'application/json'
  const token = leerToken()
  if (token) cabeceras.Authorization = `Bearer ${token}`

  // Se cancela si quien llama cancela (senal) o si se agota el tiempo; hay que distinguir ambos casos.
  const control = new AbortController()
  let tiempoAgotado = false
  const temporizador = setTimeout(() => {
    tiempoAgotado = true
    control.abort()
  }, TIEMPO_MAXIMO_MS)
  const cancelarPorQuienLlama = () => control.abort()
  if (senal?.aborted) control.abort()
  else senal?.addEventListener('abort', cancelarPorQuienLlama, { once: true })

  try {
    let respuesta: Response
    try {
      respuesta = await fetch(`/api${ruta}`, {
        method: metodo,
        headers: cabeceras,
        body: cuerpo === undefined ? undefined : JSON.stringify(cuerpo),
        signal: control.signal,
      })
    } catch (error) {
      if (esCancelacion(error) && !tiempoAgotado) throw error
      throw new ErrorApi('ERROR_RED', MENSAJE_ERROR_GENERICO)
    }

    if (respuesta.ok) {
      if (respuesta.status === 204) return undefined as T
      try {
        return (await respuesta.json()) as T
      } catch (error) {
        if (esCancelacion(error) && !tiempoAgotado) throw error
        throw new ErrorApi('ERROR_INESPERADO', MENSAJE_ERROR_GENERICO, {}, respuesta.status)
      }
    }

    const datos: unknown = await respuesta.json().catch(() => null)
    if (esCuerpoError(datos)) {
      if (datos.codigo === 'NO_AUTENTICADO') avisarNoAutenticado()
      // El contrato dice que el mensaje de ERROR_INTERNO ya es genérico; aun así se usa el del frontend
      // para que todos los fallos del servidor se vean igual.
      const mensaje = datos.codigo === 'ERROR_INTERNO' ? MENSAJE_ERROR_GENERICO : datos.mensaje
      throw new ErrorApi(datos.codigo, mensaje, datos.campos ?? {}, respuesta.status)
    }
    throw new ErrorApi(
      esSinBackend(respuesta.status) ? 'ERROR_RED' : 'ERROR_INESPERADO',
      MENSAJE_ERROR_GENERICO,
      {},
      respuesta.status,
    )
  } finally {
    clearTimeout(temporizador)
    senal?.removeEventListener('abort', cancelarPorQuienLlama)
  }
}

function esCancelacion(error: unknown): boolean {
  return error instanceof DOMException && error.name === 'AbortError'
}
