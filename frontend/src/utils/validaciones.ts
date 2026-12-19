// Validaciones del lado del cliente: son de experiencia de uso; el backend vuelve a validar (VALIDACION).
// Reglas de docs/api.md: nombre obligatorio, email válido, password de al menos 8 caracteres.

const EMAIL = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

export function validarNombre(valor: string): string | undefined {
  return valor.trim() ? undefined : 'Escribe tu nombre.'
}

export function validarEmail(valor: string): string | undefined {
  if (!valor.trim()) return 'Escribe tu correo electrónico.'
  return EMAIL.test(valor.trim()) ? undefined : 'Escribe un correo válido, por ejemplo ana@correo.com.'
}

/** Límite de BCrypt en el backend: se cuenta en bytes UTF-8, no en caracteres (docs/api.md). */
export const MAXIMO_BYTES_PASSWORD = 72

const codificador = new TextEncoder()

export function bytesUtf8(valor: string): number {
  return codificador.encode(valor).length
}

export function validarPasswordNueva(valor: string): string | undefined {
  if (valor.length < 8) return 'La contraseña debe tener al menos 8 caracteres.'
  if (bytesUtf8(valor) > MAXIMO_BYTES_PASSWORD) {
    return 'La contraseña es demasiado larga. Acórtala: la ñ y las letras con tilde cuentan como 2 y los emojis como 4, hasta un total de 72.'
  }
  return undefined
}

export function validarPasswordActual(valor: string): string | undefined {
  return valor ? undefined : 'Escribe tu contraseña.'
}

/** Mensajes de `campos` del backend («no es un correo válido») con mayúscula inicial y punto. */
export function mensajeDeCampo(mensaje: string): string {
  const texto = mensaje.trim()
  const conMayuscula = texto.charAt(0).toUpperCase() + texto.slice(1)
  return /[.!?]$/.test(conMayuscula) ? conMayuscula : `${conMayuscula}.`
}
