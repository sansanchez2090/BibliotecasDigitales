import { useRef, useState, type KeyboardEvent, type MouseEvent } from 'react'
import { Link, NavLink, useLocation, useNavigate } from 'react-router'
import { useSesion } from '../hooks/sesion/useSesion'
import { conVolver, rutas } from '../utils/rutas'
import { EnlaceBoton } from './Boton'
import estilos from './Encabezado.module.css'
import { Icono } from './Icono'

const ID_MENU = 'menu-principal'

/**
 * Encabezado con navegación principal (componente «Encabezado», con y sin sesión).
 * En escritorio la navegación siempre está visible; en móvil se abre con el botón «Menú».
 */
export function Encabezado() {
  const { estado, cerrar } = useSesion()
  const ubicacion = useLocation()
  const navegar = useNavigate()
  const aqui = `${ubicacion.pathname}${ubicacion.search}`
  // Desde login o registro no tiene sentido «volver» a la misma página.
  const enFormularioDeSesion = ubicacion.pathname === rutas.login || ubicacion.pathname === rutas.registro
  const volver = enFormularioDeSesion ? rutas.catalogo : aqui

  // El menú queda abierto solo en la página donde se abrió: al navegar se cierra solo.
  const [abiertoEn, setAbiertoEn] = useState<string | null>(null)
  const abierto = abiertoEn === aqui
  const botonMenu = useRef<HTMLButtonElement>(null)

  function cerrarSesion() {
    cerrar()
    navegar(rutas.catalogo)
  }

  function alTeclear(evento: KeyboardEvent) {
    if (evento.key === 'Escape' && abierto) {
      setAbiertoEn(null)
      botonMenu.current?.focus()
    }
  }

  // Elegir una opción (aunque sea la página actual) cierra el menú.
  function alHacerClicEnMenu(evento: MouseEvent) {
    if ((evento.target as HTMLElement).closest('a, button')) setAbiertoEn(null)
  }

  return (
    <header className={estilos.encabezado} onKeyDown={alTeclear}>
      <a href="#contenido" className={`${estilos.saltar} visualmente-oculto`}>
        Saltar al contenido
      </a>
      <div className={estilos.contenido}>
        <Link to={rutas.catalogo} className={estilos.marca}>
          <Icono nombre="libro" tamano={28} />
          Bibliotecas Bogotá
        </Link>
        <button
          ref={botonMenu}
          type="button"
          className={estilos.botonMenu}
          aria-expanded={abierto}
          aria-controls={ID_MENU}
          onClick={() => setAbiertoEn(abierto ? null : aqui)}
        >
          <Icono nombre={abierto ? 'cerrar' : 'menu'} tamano={24} />
          Menú
        </button>
        <nav
          id={ID_MENU}
          aria-label="Principal"
          className={`${estilos.navegacion} ${abierto ? estilos.abierto : ''}`}
          onClick={alHacerClicEnMenu}
        >
          <ul role="list">
            <li>
              <NavLink to={rutas.catalogo} end className={estilos.enlace}>
                Catálogo
              </NavLink>
            </li>
            {estado.tipo === 'autenticada' && (
              <>
                <li>
                  <NavLink to={rutas.misReservas} className={estilos.enlace}>
                    Mis reservas
                  </NavLink>
                </li>
                <li aria-hidden="true" className={estilos.divisor} />
                <li className={estilos.usuario}>{estado.usuario.nombre}</li>
                <li>
                  <button type="button" className={estilos.enlace} onClick={cerrarSesion}>
                    Cerrar sesión
                  </button>
                </li>
              </>
            )}
            {estado.tipo === 'anonima' && (
              <>
                <li>
                  <NavLink to={conVolver(rutas.login, volver)} className={estilos.enlace}>
                    Iniciar sesión
                  </NavLink>
                </li>
                <li>
                  <EnlaceBoton to={conVolver(rutas.registro, volver)} estilo="secundario">
                    Crear cuenta
                  </EnlaceBoton>
                </li>
              </>
            )}
          </ul>
        </nav>
      </div>
    </header>
  )
}
