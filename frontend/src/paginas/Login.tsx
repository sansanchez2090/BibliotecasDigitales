import { useRef, useState, type FormEvent } from 'react'
import { Navigate, useLocation, useNavigate, useSearchParams } from 'react-router'
import type { ErrorApi } from '../api'
import { Alerta } from '../componentes/Alerta'
import { Boton, EnlaceBoton } from '../componentes/Boton'
import { Campo } from '../componentes/Campo'
import { useIniciarSesion, useSesion } from '../hooks/sesion/useSesion'
import { useFormulario } from '../hooks/useFormulario'
import { conVolver, destinoSeguro, rutas } from '../utils/rutas'
import { validarEmail, validarPasswordActual } from '../utils/validaciones'
import estilos from './Formulario.module.css'

const VALIDADORES = { email: validarEmail, password: validarPasswordActual }
type CampoLogin = keyof typeof VALIDADORES

/** Pantalla 3b: inicio de sesión. Vuelve a la página desde la que se llegó (?volver=…). */
export function Login() {
  const sesion = useSesion()
  const navegar = useNavigate()
  const ubicacion = useLocation()
  const [parametros] = useSearchParams()
  const volver = parametros.get('volver')
  const destino = destinoSeguro(volver)
  const vieneDeUnLibro = destino.startsWith('/libros/')
  const sesionExpirada = (ubicacion.state as { sesionExpirada?: boolean } | null)?.sesionExpirada === true
  const login = useIniciarSesion()
  const formulario = useFormulario(VALIDADORES)
  const [errorGeneral, setErrorGeneral] = useState<ErrorApi | null>(null)
  const entradas = useRef<Partial<Record<CampoLogin, HTMLInputElement | null>>>({})
  const alerta = useRef<HTMLDivElement>(null)

  if (sesion.estado.tipo === 'autenticada' && !login.enCurso) return <Navigate to={destino} replace />

  async function enviar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault()
    setErrorGeneral(null)
    const conError = formulario.validarTodo()
    if (conError) {
      entradas.current[conError]?.focus()
      return
    }
    const resultado = await login.ejecutar({ email: formulario.valores.email.trim(), password: formulario.valores.password })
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
      <title>Iniciar sesión · Bibliotecas Bogotá</title>
      <form className={estilos.tarjeta} onSubmit={enviar} noValidate aria-labelledby="titulo-login">
        <div className={estilos.cabecera}>
          <h1 id="titulo-login" className="texto-titulo-1">
            Iniciar sesión
          </h1>
          <p className="texto-secundario">
            {vieneDeUnLibro
              ? 'Inicia sesión para reservar. Después volverás al libro.'
              : 'Inicia sesión para reservar libros y ver tus reservas.'}
          </p>
        </div>

        {sesionExpirada && !errorGeneral && (
          <Alerta tipo="info" titulo="Tu sesión expiró">
            <p>Inicia sesión de nuevo para continuar.</p>
          </Alerta>
        )}
        {errorGeneral && (
          <Alerta ref={alerta} tipo="error" titulo="No pudimos iniciar sesión">
            <p>{errorGeneral.mensaje}</p>
          </Alerta>
        )}

        <Campo
          ref={(el) => {
            entradas.current.email = el
          }}
          etiqueta="Correo electrónico"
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
          name="password"
          type="password"
          autoComplete="current-password"
          required
          value={valores.password}
          error={errores.password}
          onChange={(e) => cambiar('password', e.target.value)}
          onBlur={() => salir('password')}
        />

        <Boton type="submit" anchoCompleto enCurso={login.enCurso} textoEnCurso="Iniciando sesión…">
          Iniciar sesión
        </Boton>

        <p className={estilos.alternativa}>
          ¿No tienes cuenta?
          <EnlaceBoton to={volver ? conVolver(rutas.registro, destino) : rutas.registro} estilo="texto">
            Crear cuenta
          </EnlaceBoton>
        </p>
      </form>
    </div>
  )
}
