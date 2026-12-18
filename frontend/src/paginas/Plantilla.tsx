import { useEffect, useRef } from 'react'
import { Outlet, useLocation } from 'react-router'
import { Encabezado } from '../componentes/Encabezado'
import estilos from './Plantilla.module.css'

/** Estructura común: encabezado + <main>. Al cambiar de página, el foco pasa al contenido principal. */
export function Plantilla() {
  const { pathname } = useLocation()
  const principal = useRef<HTMLElement>(null)
  const primeraCarga = useRef(true)

  useEffect(() => {
    if (primeraCarga.current) {
      primeraCarga.current = false
      return
    }
    principal.current?.focus()
    window.scrollTo(0, 0)
  }, [pathname])

  return (
    <>
      <Encabezado />
      <main id="contenido" ref={principal} tabIndex={-1} className={estilos.principal}>
        <Outlet />
      </main>
    </>
  )
}
