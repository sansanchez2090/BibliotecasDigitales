import { api, type LibroDetalle, type LibroResumen, type Reserva } from '../api'
import { useConsulta } from './useConsulta'
import { useMutacion } from './useMutacion'

/** GET /api/libros?q=… */
export function useLibros(q: string) {
  return useConsulta<LibroResumen[]>(`libros:${q}`, (senal) => api.listarLibros(q, senal))
}

/** GET /api/libros/{id}. Con un id inválido no consulta (la página muestra «no encontrado»). */
export function useLibro(id: number) {
  return useConsulta<LibroDetalle>(Number.isInteger(id) && id > 0 ? `libro:${id}` : null, (senal) =>
    api.obtenerLibro(id, senal),
  )
}

/** GET /api/reservas (solo las activas del usuario). */
export function useReservas() {
  return useConsulta<Reserva[]>('reservas', (senal) => api.listarReservas(senal))
}

/** POST /api/reservas */
export function useReservar() {
  return useMutacion(api.crearReserva)
}

/** DELETE /api/reservas/{id} */
export function useCancelarReserva() {
  return useMutacion(api.cancelarReserva)
}
