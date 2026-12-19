// Implementación en memoria de la API, solo mientras el backend no tenga endpoints.
// Aplica las reglas y los errores de docs/api.md para poder recorrer el flujo completo.
// Guarda usuarios y reservas en localStorage para que sobrevivan a una recarga.
// Se elimina al conectar el backend.

import { ErrorApi } from '../errores'
import type { ServicioApi } from '../servicio'
import { avisarNoAutenticado, leerToken } from '../token'
import type {
  CodigoError,
  DisponibilidadSede,
  LibroDetalle,
  LibroResumen,
  Reserva,
  RespuestaSesion,
  Sede,
  Usuario,
} from '../tipos'
import { EJEMPLARES, LIBROS, SEDES, type SedeEjemplo } from './datos'

interface UsuarioGuardado extends Usuario {
  /** Solo datos de ejemplo locales: nunca se envía a ningún servidor. */
  password: string
}

interface ReservaGuardada {
  id: number
  usuarioId: number
  libroId: number
  sedeId: number
  ejemplarId: number
  activa: boolean
  creadaEn: string
  fechaLimite: string
}

interface Estado {
  usuarios: UsuarioGuardado[]
  reservas: ReservaGuardada[]
}

const CLAVE = 'bibliotecas.datosEjemplo'
const LIMITE_RESERVAS = 3
const HORAS_PARA_RECOGER = 48
const RETARDO_MS = 350

function cargar(): Estado {
  try {
    const crudo = localStorage.getItem(CLAVE)
    if (crudo) return JSON.parse(crudo) as Estado
  } catch {
    // Datos corruptos: se empieza de cero.
  }
  return { usuarios: [], reservas: [] }
}

const estado: Estado = cargar()

function guardar(): void {
  localStorage.setItem(CLAVE, JSON.stringify(estado))
}

function esperar(senal?: AbortSignal): Promise<void> {
  return new Promise((resolver, rechazar) => {
    const temporizador = setTimeout(resolver, RETARDO_MS)
    senal?.addEventListener('abort', () => {
      clearTimeout(temporizador)
      rechazar(new DOMException('Cancelada', 'AbortError'))
    })
  })
}

const HTTP: Record<CodigoError, number> = {
  VALIDACION: 400,
  NO_AUTENTICADO: 401,
  CREDENCIALES_INVALIDAS: 401,
  NO_ENCONTRADO: 404,
  EMAIL_EN_USO: 409,
  LIMITE_RESERVAS: 409,
  RESERVA_DUPLICADA: 409,
  SIN_EJEMPLAR_DISPONIBLE: 409,
  RESERVA_NO_ACTIVA: 409,
  METODO_NO_PERMITIDO: 405,
  ERROR_INTERNO: 500,
}

function fallar(codigo: CodigoError, mensaje: string, campos?: Record<string, string>): never {
  if (codigo === 'NO_AUTENTICADO') avisarNoAutenticado()
  throw new ErrorApi(codigo, mensaje, campos, HTTP[codigo])
}

const EMAIL_VALIDO = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

function normalizar(texto: string): string {
  return texto.normalize('NFD').replace(/\p{Diacritic}/gu, '').toLowerCase()
}

/** ISO 8601 en hora de Bogotá (UTC−5, sin horario de verano), sin milisegundos. */
function isoBogota(instante: number): string {
  return new Date(instante - 5 * 3_600_000).toISOString().slice(0, 19) + '-05:00'
}

function usuarioActual(): UsuarioGuardado {
  const token = leerToken()
  const id = token?.startsWith('ejemplo.') ? Number(token.slice('ejemplo.'.length)) : NaN
  const usuario = estado.usuarios.find((u) => u.id === id)
  if (!usuario) fallar('NO_AUTENTICADO', 'Tu sesión expiró. Inicia sesión de nuevo.')
  return usuario
}

function sesion(usuario: UsuarioGuardado): RespuestaSesion {
  const { id, nombre, email } = usuario
  return { token: `ejemplo.${id}`, usuario: { id, nombre, email } }
}

function aSede({ id, nombre, direccion, horario }: SedeEjemplo): Sede {
  return { id, nombre, direccion, horario }
}

function ejemplarReservado(ejemplarId: number): boolean {
  return estado.reservas.some((r) => r.activa && r.ejemplarId === ejemplarId)
}

function esReservable(ejemplar: (typeof EJEMPLARES)[number]): boolean {
  return ejemplar.estado === 'disponible' && !ejemplarReservado(ejemplar.id)
}

function disponibilidad(libroId: number): DisponibilidadSede[] {
  const delLibro = EJEMPLARES.filter((e) => e.libroId === libroId)
  return SEDES.filter((s) => delLibro.some((e) => e.sedeId === s.id))
    .sort((a, b) => a.nombre.localeCompare(b.nombre, 'es'))
    .map((sede) => {
      const enSede = delLibro.filter((e) => e.sedeId === sede.id)
      if (enSede.some(esReservable)) {
        return { sede: aSede(sede), estado: 'DISPONIBLE', fechaDevolucion: null }
      }
      const devoluciones = enSede
        .filter((e) => e.estado === 'prestado' && e.fechaDevolucion)
        .map((e) => e.fechaDevolucion as string)
        .sort()
      if (devoluciones.length > 0) {
        return { sede: aSede(sede), estado: 'PRESTADO', fechaDevolucion: devoluciones[0] ?? null }
      }
      return { sede: aSede(sede), estado: 'RESERVADO', fechaDevolucion: null }
    })
}

function aReserva(r: ReservaGuardada): Reserva {
  const libro = LIBROS.find((l) => l.id === r.libroId)
  const sede = SEDES.find((s) => s.id === r.sedeId)
  if (!libro || !sede) throw new ErrorApi('ERROR_INESPERADO', 'Datos de ejemplo inconsistentes.')
  return {
    id: r.id,
    libro: { id: libro.id, titulo: libro.titulo, autor: libro.autor },
    sede: aSede(sede),
    estado: 'ACTIVA',
    creadaEn: r.creadaEn,
    fechaLimite: r.fechaLimite,
  }
}

export const apiEjemplo: ServicioApi = {
  async registrar({ nombre, email, password }) {
    await esperar()
    const campos: Record<string, string> = {}
    if (!nombre?.trim()) campos.nombre = 'es obligatorio'
    if (!EMAIL_VALIDO.test(email ?? '')) campos.email = 'no es un correo válido'
    if ((password ?? '').length < 8) campos.password = 'debe tener al menos 8 caracteres'
    else if (new TextEncoder().encode(password).length > 72) campos.password = 'puede tener como máximo 72 bytes'
    if (Object.keys(campos).length > 0) fallar('VALIDACION', 'Revisa los datos del formulario.', campos)
    const correo = email.trim().toLowerCase()
    if (estado.usuarios.some((u) => u.email === correo)) {
      fallar('EMAIL_EN_USO', 'Ya existe una cuenta con ese correo. Inicia sesión o usa otro correo.')
    }
    const usuario = { id: estado.usuarios.length + 1, nombre: nombre.trim(), email: correo, password }
    estado.usuarios.push(usuario)
    guardar()
    return sesion(usuario)
  },

  async iniciarSesion({ email, password }) {
    await esperar()
    const campos: Record<string, string> = {}
    if (!EMAIL_VALIDO.test(email ?? '')) campos.email = 'no es un correo válido'
    if (!password) campos.password = 'es obligatoria'
    if (Object.keys(campos).length > 0) fallar('VALIDACION', 'Revisa los datos del formulario.', campos)
    const usuario = estado.usuarios.find((u) => u.email === email.trim().toLowerCase())
    if (!usuario || usuario.password !== password) {
      fallar('CREDENCIALES_INVALIDAS', 'Email o contraseña incorrectos.')
    }
    return sesion(usuario)
  },

  async obtenerUsuarioActual(senal) {
    await esperar(senal)
    const { id, nombre, email } = usuarioActual()
    return { id, nombre, email }
  },

  async listarLibros(q, senal) {
    await esperar(senal)
    const filtro = normalizar(q?.trim() ?? '')
    return LIBROS.filter((l) => !filtro || normalizar(l.titulo).includes(filtro) || normalizar(l.autor).includes(filtro))
      .sort((a, b) => a.titulo.localeCompare(b.titulo, 'es'))
      .map<LibroResumen>(({ id, titulo, autor, genero, anio }) => ({
        id,
        titulo,
        autor,
        genero,
        anio,
        sedesDisponibles: disponibilidad(id).filter((d) => d.estado === 'DISPONIBLE').length,
      }))
  },

  async obtenerLibro(id, senal) {
    await esperar(senal)
    const libro = LIBROS.find((l) => l.id === id)
    if (!libro) fallar('NO_ENCONTRADO', 'No encontramos ese libro.')
    return { ...libro, disponibilidad: disponibilidad(id) } satisfies LibroDetalle
  },

  async listarSedes(senal) {
    await esperar(senal)
    return SEDES.map((s) => ({ ...s }))
  },

  async crearReserva({ libroId, sedeId }) {
    await esperar()
    const usuario = usuarioActual()
    if (!Number.isInteger(libroId) || !Number.isInteger(sedeId)) {
      fallar('VALIDACION', 'Revisa los datos de la reserva.', { libroId: 'es obligatorio', sedeId: 'es obligatorio' })
    }
    if (!LIBROS.some((l) => l.id === libroId) || !SEDES.some((s) => s.id === sedeId)) {
      fallar('NO_ENCONTRADO', 'No encontramos ese libro o esa sede.')
    }
    const activas = estado.reservas.filter((r) => r.activa && r.usuarioId === usuario.id)
    if (activas.length >= LIMITE_RESERVAS) {
      fallar('LIMITE_RESERVAS', 'Ya tienes 3 reservas activas. Cancela una para poder reservar otro libro.')
    }
    if (activas.some((r) => r.libroId === libroId)) {
      fallar('RESERVA_DUPLICADA', 'Ya tienes una reserva activa de este libro. Puedes verla en «Mis reservas».')
    }
    const ejemplar = EJEMPLARES.find((e) => e.libroId === libroId && e.sedeId === sedeId && esReservable(e))
    if (!ejemplar) {
      fallar('SIN_EJEMPLAR_DISPONIBLE', 'Esta sede ya no tiene ejemplares disponibles de este libro. Elige otra sede.')
    }
    const ahora = Date.now()
    const reserva: ReservaGuardada = {
      id: estado.reservas.length + 1,
      usuarioId: usuario.id,
      libroId,
      sedeId,
      ejemplarId: ejemplar.id,
      activa: true,
      creadaEn: isoBogota(ahora),
      fechaLimite: isoBogota(ahora + HORAS_PARA_RECOGER * 3_600_000),
    }
    estado.reservas.push(reserva)
    guardar()
    return aReserva(reserva)
  },

  async listarReservas(senal) {
    await esperar(senal)
    const usuario = usuarioActual()
    return estado.reservas
      .filter((r) => r.activa && r.usuarioId === usuario.id)
      .sort((a, b) => a.fechaLimite.localeCompare(b.fechaLimite))
      .map(aReserva)
  },

  async cancelarReserva(id) {
    await esperar()
    const usuario = usuarioActual()
    const reserva = estado.reservas.find((r) => r.id === id && r.usuarioId === usuario.id)
    if (!reserva) fallar('NO_ENCONTRADO', 'No encontramos esa reserva.')
    if (!reserva.activa) fallar('RESERVA_NO_ACTIVA', 'Esta reserva ya estaba cancelada.')
    reserva.activa = false
    guardar()
  },
}
