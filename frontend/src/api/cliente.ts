import { ErrorApi, esCuerpoError } from './errores'
import { avisarNoAutenticado, leerToken } from './token'

type Metodo = 'GET' | 'POST' | 'DELETE'

interface OpcionesPeticion {
  metodo?: Metodo
  cuerpo?: unknown
  senal?: AbortSignal
}

/**
 * Único punto por el que pasan las llamadas HTTP: agrega el token, serializa JSON
 * y convierte el formato de error del backend (codigo, mensaje, campos) en un ErrorApi.
 */
export async function pedir<T>(ruta: string, opciones: OpcionesPeticion = {}): Promise<T> {
  const { metodo = 'GET', cuerpo, senal } = opciones
  const cabeceras: Record<string, string> = { Accept: 'application/json' }
  if (cuerpo !== undefined) cabeceras['Content-Type'] = 'application/json'
  const token = leerToken()
  if (token) cabeceras.Authorization = `Bearer ${token}`

  let respuesta: Response
  try {
    respuesta = await fetch(`/api${ruta}`, {
      method: metodo,
      headers: cabeceras,
      body: cuerpo === undefined ? undefined : JSON.stringify(cuerpo),
      signal: senal,
    })
  } catch (error) {
    if (error instanceof DOMException && error.name === 'AbortError') throw error
    throw new ErrorApi('ERROR_RED', 'No pudimos conectarnos con el servidor. Revisa tu conexión e inténtalo de nuevo.')
  }

  if (respuesta.ok) {
    if (respuesta.status === 204) return undefined as T
    return (await respuesta.json()) as T
  }

  const datos: unknown = await respuesta.json().catch(() => null)
  if (esCuerpoError(datos)) {
    if (datos.codigo === 'NO_AUTENTICADO') avisarNoAutenticado()
    throw new ErrorApi(datos.codigo, datos.mensaje, datos.campos ?? {}, respuesta.status)
  }
  throw new ErrorApi(
    'ERROR_INESPERADO',
    'Ocurrió un error inesperado. Inténtalo de nuevo en unos minutos.',
    {},
    respuesta.status,
  )
}
