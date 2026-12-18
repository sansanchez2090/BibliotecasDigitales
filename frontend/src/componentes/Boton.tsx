import type { ButtonHTMLAttributes, MouseEvent, Ref } from 'react'
import { Link, type LinkProps } from 'react-router'
import estilos from './Boton.module.css'

export type EstiloBoton = 'primario' | 'secundario' | 'peligro' | 'texto'

function clases(estilo: EstiloBoton, anchoCompleto: boolean, extra?: string): string {
  return [estilos.boton, estilos[estilo], anchoCompleto && estilos.anchoCompleto, extra].filter(Boolean).join(' ')
}

interface PropsBoton extends ButtonHTMLAttributes<HTMLButtonElement> {
  estilo?: EstiloBoton
  anchoCompleto?: boolean
  /** Mientras la acción está en curso el botón sigue enfocable, pero no se puede volver a activar. */
  enCurso?: boolean
  textoEnCurso?: string
  ref?: Ref<HTMLButtonElement>
}

/** Botón de acción (componente «Botón» de Figma). */
export function Boton({
  estilo = 'primario',
  anchoCompleto = false,
  enCurso = false,
  textoEnCurso,
  type = 'button',
  className,
  onClick,
  children,
  ...resto
}: PropsBoton) {
  function alHacerClic(evento: MouseEvent<HTMLButtonElement>) {
    if (enCurso) {
      evento.preventDefault()
      return
    }
    onClick?.(evento)
  }

  return (
    <button
      type={type}
      className={clases(estilo, anchoCompleto, className)}
      aria-disabled={enCurso || undefined}
      onClick={alHacerClic}
      {...resto}
    >
      {enCurso && textoEnCurso ? textoEnCurso : children}
    </button>
  )
}

interface PropsEnlace extends LinkProps {
  estilo?: EstiloBoton
  anchoCompleto?: boolean
}

/** Navegación con aspecto de botón (por ejemplo «Ir al catálogo»). Sigue siendo un enlace. */
export function EnlaceBoton({ estilo = 'primario', anchoCompleto = false, className, ...resto }: PropsEnlace) {
  return <Link className={clases(estilo, anchoCompleto, className)} {...resto} />
}
