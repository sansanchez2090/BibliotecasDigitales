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

export function validarPasswordNueva(valor: string): string | undefined {
  return valor.length >= 8 ? undefined : 'La contraseña debe tener al menos 8 caracteres.'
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
