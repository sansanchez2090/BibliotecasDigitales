// Guarda el JWT entre recargas. El cierre de sesión solo lo descarta (no hay endpoint de logout).

const CLAVE = 'bibliotecas.token'

export function leerToken(): string | null {
  try {
    return localStorage.getItem(CLAVE)
  } catch {
    return null
  }
}

export function guardarToken(token: string): void {
  localStorage.setItem(CLAVE, token)
}

export function borrarToken(): void {
  localStorage.removeItem(CLAVE)
}

type Escucha = () => void
let alNoAutenticado: Escucha | null = null

/** La sesión registra aquí qué hacer cuando cualquier llamada responde NO_AUTENTICADO. */
export function registrarAlNoAutenticado(escucha: Escucha | null): void {
  alNoAutenticado = escucha
}

export function avisarNoAutenticado(): void {
  alNoAutenticado?.()
}
