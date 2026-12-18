import { apiEjemplo } from './ejemplo/apiEjemplo'
import type { ServicioApi } from './servicio'

/**
 * Implementación que usa la aplicación.
 * Mientras el backend no tenga endpoints se usan datos de ejemplo en memoria.
 * Para conectar el backend: `export const api: ServicioApi = apiHttp` (de './apiHttp') y borrar ./ejemplo.
 */
export const api: ServicioApi = apiEjemplo

export { ErrorApi, aErrorApi } from './errores'
export type * from './tipos'
