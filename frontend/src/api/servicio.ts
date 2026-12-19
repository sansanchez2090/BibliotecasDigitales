import type {
  LibroDetalle,
  LibroResumen,
  Reserva,
  RespuestaSesion,
  SedeConUbicacion,
  SolicitudLogin,
  SolicitudRegistro,
  SolicitudReserva,
  Usuario,
} from './tipos'

/**
 * Operaciones de la API tal como las define docs/api.md.
 * La implementación es `apiHttp`; la interfaz permite sustituirla en pruebas sin tocar las pantallas.
 */
export interface ServicioApi {
  registrar(datos: SolicitudRegistro): Promise<RespuestaSesion>
  iniciarSesion(datos: SolicitudLogin): Promise<RespuestaSesion>
  obtenerUsuarioActual(senal?: AbortSignal): Promise<Usuario>
  listarLibros(q?: string, senal?: AbortSignal): Promise<LibroResumen[]>
  obtenerLibro(id: number, senal?: AbortSignal): Promise<LibroDetalle>
  listarSedes(senal?: AbortSignal): Promise<SedeConUbicacion[]>
  crearReserva(datos: SolicitudReserva): Promise<Reserva>
  listarReservas(senal?: AbortSignal): Promise<Reserva[]>
  cancelarReserva(id: number): Promise<void>
}
