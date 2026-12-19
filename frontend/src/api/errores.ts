import { CODIGOS_ERROR, type CodigoError, type CuerpoError } from './tipos'

/**
 * Códigos que genera el propio cliente cuando no hay un cuerpo de error del backend.
 * No forman parte del contrato.
 * - ERROR_RED: el backend no respondió (sin conexión, servidor caído o sin respuesta a tiempo).
 * - ERROR_INESPERADO: respondió, pero con algo que no sigue el formato de error del contrato.
 */
export type CodigoErrorCliente = 'ERROR_RED' | 'ERROR_INESPERADO'

/**
 * Mensaje que se muestra cuando el problema es del servidor (ERROR_INTERNO) o el backend no responde.
 * No da detalles técnicos: no le sirven a quien usa la aplicación.
 */
export const MENSAJE_ERROR_GENERICO = 'No pudimos completar la solicitud en este momento. Inténtalo de nuevo en unos minutos.'

/** Error tipado de cualquier llamada a la API. `mensaje` está listo para mostrarse al usuario. */
export class ErrorApi extends Error {
  readonly codigo: CodigoError | CodigoErrorCliente
  readonly campos: Readonly<Record<string, string>>
  readonly estadoHttp: number | null

  constructor(
    codigo: CodigoError | CodigoErrorCliente,
    mensaje: string,
    campos: Record<string, string> = {},
    estadoHttp: number | null = null,
  ) {
    super(mensaje)
    this.name = 'ErrorApi'
    this.codigo = codigo
    this.campos = campos
    this.estadoHttp = estadoHttp
  }

  get mensaje(): string {
    return this.message
  }
}

export function esCuerpoError(valor: unknown): valor is CuerpoError {
  if (typeof valor !== 'object' || valor === null) return false
  const { codigo, mensaje, campos } = valor as Record<string, unknown>
  return (
    typeof codigo === 'string' &&
    (CODIGOS_ERROR as readonly string[]).includes(codigo) &&
    typeof mensaje === 'string' &&
    (campos === undefined || (typeof campos === 'object' && campos !== null))
  )
}

/** Convierte cualquier error en un ErrorApi para que la interfaz lo trate igual. */
export function aErrorApi(error: unknown): ErrorApi {
  if (error instanceof ErrorApi) return error
  return new ErrorApi('ERROR_INESPERADO', MENSAJE_ERROR_GENERICO)
}
