import { apiHttp } from './apiHttp'
import type { ServicioApi } from './servicio'

/** Implementación que usa la aplicación: el backend real (rutas de docs/api.md). */
export const api: ServicioApi = apiHttp

export { ErrorApi, aErrorApi } from './errores'
export type * from './tipos'
