import { pedir } from './cliente'
import type { ServicioApi } from './servicio'
import type {
  LibroDetalle,
  LibroResumen,
  Reserva,
  RespuestaSesion,
  SedeConUbicacion,
  Usuario,
} from './tipos'

/** Implementación contra el backend real (rutas de docs/api.md). */
export const apiHttp: ServicioApi = {
  registrar: (datos) => pedir<RespuestaSesion>('/auth/registro', { metodo: 'POST', cuerpo: datos }),
  iniciarSesion: (datos) => pedir<RespuestaSesion>('/auth/login', { metodo: 'POST', cuerpo: datos }),
  obtenerUsuarioActual: (senal) => pedir<Usuario>('/auth/me', { senal }),

  listarLibros: (q, senal) => {
    const consulta = q?.trim() ? `?${new URLSearchParams({ q: q.trim() })}` : ''
    return pedir<LibroResumen[]>(`/libros${consulta}`, { senal })
  },
  obtenerLibro: (id, senal) => pedir<LibroDetalle>(`/libros/${id}`, { senal }),
  listarSedes: (senal) => pedir<SedeConUbicacion[]>('/sedes', { senal }),

  crearReserva: (datos) => pedir<Reserva>('/reservas', { metodo: 'POST', cuerpo: datos }),
  listarReservas: (senal) => pedir<Reserva[]>('/reservas', { senal }),
  cancelarReserva: (id) => pedir<void>(`/reservas/${id}`, { metodo: 'DELETE' }),
}
