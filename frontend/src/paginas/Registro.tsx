import { useRef, useState, type FormEvent } from 'react'
import { Navigate, useNavigate, useSearchParams } from 'react-router'
import type { ErrorApi } from '../api'
import { Alerta } from '../componentes/Alerta'
import { Boton, EnlaceBoton } from '../componentes/Boton'
import { Campo } from '../componentes/Campo'
import { useRegistro, useSesion } from '../hooks/sesion/useSesion'
import { useFormulario } from '../hooks/useFormulario'
import { conVolver, destinoSeguro, rutas } from '../utils/rutas'
import { validarEmail, validarNombre, validarPasswordNueva } from '../utils/validaciones'
import estilos from './Formulario.module.css'

const VALIDADORES = { nombre: validarNombre, email: validarEmail, password: validarPasswordNueva }
type CampoRegistro = keyof typeof VALIDADORES

/** Pantalla 3a: registro. Al crear la cuenta se inicia sesión y se vuelve a donde estaba. */
export function Registro() {
  const sesion = useSesion()
  const navegar = useNavigate()
  const [parametros] = useSearchParams()
  const volver = parametros.get('volver')
  const destino = destinoSeguro(volver)
  const registro = useRegistro()
  const formulario = useFormulario(VALIDADORES)
  const [errorGeneral, setErrorGeneral] = useState<ErrorApi | null>(null)
  const entradas = useRef<Partial<Record<CampoRegistro, HTMLInputElement | null>>>({})
  const alerta = useRef<HTMLDivElement>(null)

  if (sesion.estado.tipo === 'autenticada' && !registro.enCurso) return <Navigate to={destino} replace />

  async function enviar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault()
    setErrorGeneral(null)
    const conError = formulario.validarTodo()
    if (conError) {
      entradas.current[conError]?.focus()
      return
    }
    const { nombre, email, password } = formulario.valores
    const resultado = await registro.ejecutar({ nombre: nombre.trim(), email: email.trim(), password })
    if (resultado.ok) {
      sesion.iniciar(resultado.valor)
      navegar(destino, { replace: true })
      return
    }
    const campo = resultado.error.codigo === 'VALIDACION' ? formulario.aplicarErroresServidor(resultado.error.campos) : null
    if (campo) {
      entradas.current[campo]?.focus()
    } else {
      setErrorGeneral(resultado.error)
      requestAnimationFrame(() => alerta.current?.focus())
    }
  }

  const { valores, errores, cambiar, salir } = formulario

  return (
    <div className={estilos.contenedor}>
      <title>Crear cuenta · Bibliotecas Bogotá</title>
      <form className={estilos.tarjeta} onSubmit={enviar} noValidate aria-labelledby="titulo-registro">
        <div className={estilos.cabecera}>
          <h1 id="titulo-registro" className="texto-titulo-1">
            Crear cuenta
          </h1>
          <p className="texto-secundario">
            Con tu cuenta puedes reservar hasta 3 libros y recogerlos en la sede que elijas. Todos los campos son
            obligatorios.
          </p>
        </div>

        {errorGeneral && (
          <Alerta ref={alerta} tipo="error" titulo="No pudimos crear tu cuenta">
            <p>{errorGeneral.mensaje}</p>
          </Alerta>
        )}

        <Campo
          ref={(el) => {
            entradas.current.nombre = el
          }}
          etiqueta="Nombre completo"
          name="nombre"
          autoComplete="name"
          required
          value={valores.nombre}
          error={errores.nombre}
          onChange={(e) => cambiar('nombre', e.target.value)}
          onBlur={() => salir('nombre')}
        />
        <Campo
          ref={(el) => {
            entradas.current.email = el
          }}
          etiqueta="Correo electrónico"
          ayuda="Ejemplo: ana@correo.com"
          name="email"
          type="email"
          autoComplete="email"
          autoCorrect="off"
          autoCapitalize="none"
          spellCheck={false}
          required
          value={valores.email}
          error={errores.email}
          onChange={(e) => cambiar('email', e.target.value)}
          onBlur={() => salir('email')}
        />
        <Campo
          ref={(el) => {
            entradas.current.password = el
          }}
          etiqueta="Contraseña"
          ayuda="Entre 8 y 72 caracteres (la ñ y las tildes cuentan doble; los emojis, cuádruple)"
          name="password"
          type="password"
          autoComplete="new-password"
          minLength={8}
          required
          value={valores.password}
          error={errores.password}
          onChange={(e) => cambiar('password', e.target.value)}
          onBlur={() => salir('password')}
        />

        <Boton type="submit" anchoCompleto enCurso={registro.enCurso} textoEnCurso="Creando cuenta…">
          Crear cuenta
        </Boton>

        <p className={estilos.alternativa}>
          ¿Ya tienes cuenta?
          <EnlaceBoton to={volver ? conVolver(rutas.login, destino) : rutas.login} estilo="texto">
            Iniciar sesión
          </EnlaceBoton>
        </p>
      </form>
    </div>
  )
}
