/** Rutas de la aplicación en un solo lugar. */
export const rutas = {
  catalogo: '/',
  libro: (id: number) => `/libros/${id}`,
  registro: '/registro',
  login: '/login',
  misReservas: '/mis-reservas',
} as const

/** Agrega ?volver=… para regresar a la página actual después de iniciar sesión. */
export function conVolver(ruta: string, volver: string): string {
  return `${ruta}?${new URLSearchParams({ volver })}`
}

/**
 * Solo acepta rutas internas («/libros/2»). Evita redirecciones abiertas
 * como «//sitio-externo.com» o «https://…».
 */
export function destinoSeguro(volver: string | null): string {
  if (volver && volver.startsWith('/') && !volver.startsWith('//') && !volver.startsWith('/\\')) return volver
  return rutas.catalogo
}
