import type { CodigoError, CuerpoError } from './tipos'

/**
 * Códigos que genera el propio cliente cuando no hay un cuerpo de error del backend.
 * No forman parte del contrato.
 */
export type CodigoErrorCliente = 'ERROR_RED' | 'ERROR_INESPERADO'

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

const CODIGOS: readonly CodigoError[] = [
  'VALIDACION',
  'NO_AUTENTICADO',
  'CREDENCIALES_INVALIDAS',
  'NO_ENCONTRADO',
  'EMAIL_EN_USO',
  'LIMITE_RESERVAS',
  'RESERVA_DUPLICADA',
  'SIN_EJEMPLAR_DISPONIBLE',
  'RESERVA_NO_ACTIVA',
]

export function esCuerpoError(valor: unknown): valor is CuerpoError {
  if (typeof valor !== 'object' || valor === null) return false
  const { codigo, mensaje, campos } = valor as Record<string, unknown>
  return (
    typeof codigo === 'string' &&
    (CODIGOS as readonly string[]).includes(codigo) &&
    typeof mensaje === 'string' &&
    (campos === undefined || (typeof campos === 'object' && campos !== null))
  )
}

/** Convierte cualquier error en un ErrorApi para que la interfaz lo trate igual. */
export function aErrorApi(error: unknown): ErrorApi {
  if (error instanceof ErrorApi) return error
  return new ErrorApi('ERROR_INESPERADO', 'Ocurrió un error inesperado. Inténtalo de nuevo.')
}
