// Fechas en español y en la zona horaria de Bogotá, como piden los bocetos.

const ZONA_BOGOTA = 'America/Bogota'

const formatoFecha = new Intl.DateTimeFormat('es-CO', {
  day: 'numeric',
  month: 'long',
  year: 'numeric',
  // Las fechas sin hora («2027-01-09») se leen como medianoche UTC y se formatean en UTC
  // para que el día no cambie por la diferencia horaria.
  timeZone: 'UTC',
})

const formatoFechaHora = new Intl.DateTimeFormat('es-CO', {
  day: 'numeric',
  month: 'long',
  year: 'numeric',
  hour: 'numeric',
  minute: '2-digit',
  timeZone: ZONA_BOGOTA,
})

/** «2027-01-09» → «9 de enero de 2027». */
export function formatearFecha(fecha: string): string {
  return formatoFecha.format(new Date(`${fecha}T00:00:00Z`))
}

/** «2026-12-20T10:30:00-05:00» → «20 de diciembre de 2026, 10:30 a. m.» (hora de Bogotá). */
export function formatearFechaHora(fechaHora: string): string {
  return formatoFechaHora.format(new Date(fechaHora))
}
