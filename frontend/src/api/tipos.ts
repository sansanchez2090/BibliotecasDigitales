// Tipos de las peticiones y respuestas de la API. Deben coincidir exactamente con docs/api.md.

// ---------- Errores ----------

/** Códigos de error del contrato (tabla de «Formato de error» en docs/api.md). */
export const CODIGOS_ERROR = [
  'VALIDACION',
  'NO_AUTENTICADO',
  'CREDENCIALES_INVALIDAS',
  'NO_ENCONTRADO',
  'EMAIL_EN_USO',
  'LIMITE_RESERVAS',
  'RESERVA_DUPLICADA',
  'SIN_EJEMPLAR_DISPONIBLE',
  'RESERVA_NO_ACTIVA',
  'METODO_NO_PERMITIDO',
  'ERROR_INTERNO',
] as const

export type CodigoError = (typeof CODIGOS_ERROR)[number]

export interface CuerpoError {
  codigo: CodigoError
  mensaje: string
  /** Solo en errores de VALIDACION: campo → mensaje. */
  campos?: Record<string, string>
}

// ---------- Autenticación ----------

export interface Usuario {
  id: number
  nombre: string
  email: string
}

export interface SolicitudRegistro {
  nombre: string
  email: string
  password: string
}

export interface SolicitudLogin {
  email: string
  password: string
}

/** Respuesta de POST /api/auth/registro y POST /api/auth/login. */
export interface RespuestaSesion {
  token: string
  usuario: Usuario
}

// ---------- Catálogo ----------

export interface Sede {
  id: number
  nombre: string
  direccion: string
  horario: string
}

/** Elemento de GET /api/sedes. */
export interface SedeConUbicacion extends Sede {
  latitud: number
  longitud: number
}

/** Elemento de GET /api/libros. */
export interface LibroResumen {
  id: number
  titulo: string
  autor: string
  genero: string
  anio: number
  /** Cuántas sedes tienen al menos un ejemplar reservable ahora. */
  sedesDisponibles: number
}

export type EstadoSede = 'DISPONIBLE' | 'PRESTADO' | 'RESERVADO'

export interface DisponibilidadSede {
  sede: Sede
  estado: EstadoSede
  /** Fecha sin hora (por ejemplo «2027-01-09»); solo cuando el estado es PRESTADO. */
  fechaDevolucion: string | null
}

/** Respuesta de GET /api/libros/{id}. */
export interface LibroDetalle {
  id: number
  titulo: string
  autor: string
  genero: string
  anio: number
  paginas: number
  sinopsis: string
  /** Solo sedes con al menos un ejemplar del libro, ordenadas por nombre. */
  disponibilidad: DisponibilidadSede[]
}

// ---------- Reservas ----------

export interface SolicitudReserva {
  libroId: number
  sedeId: number
}

/** El contrato solo documenta reservas ACTIVA: GET /api/reservas devuelve solo las activas. */
export type EstadoReserva = 'ACTIVA'

export interface Reserva {
  id: number
  libro: Pick<LibroResumen, 'id' | 'titulo' | 'autor'>
  sede: Sede
  estado: EstadoReserva
  /** ISO 8601 con zona de Bogotá, por ejemplo «2026-12-18T10:30:00-05:00». */
  creadaEn: string
  /** creadaEn + 48 horas. */
  fechaLimite: string
}
