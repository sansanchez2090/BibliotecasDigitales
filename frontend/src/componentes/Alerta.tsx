import type { ReactNode, Ref } from 'react'
import estilos from './Alerta.module.css'
import { Icono } from './Icono'

export type TipoAlerta = 'error' | 'exito' | 'info'

interface Props {
  tipo: TipoAlerta
  titulo: string
  children?: ReactNode
  className?: string
  /** Permite mover el foco a la alerta (por ejemplo, después de cerrar un diálogo). */
  ref?: Ref<HTMLDivElement>
}

/**
 * Mensaje de estado (componente «Alerta» de Figma).
 * Error → role="alert" (se anuncia de inmediato); éxito e info → role="status".
 */
export function Alerta({ tipo, titulo, children, className, ref }: Props) {
  return (
    <div
      ref={ref}
      tabIndex={-1}
      role={tipo === 'error' ? 'alert' : 'status'}
      className={[estilos.alerta, estilos[tipo], className].filter(Boolean).join(' ')}
    >
      <Icono nombre={tipo === 'exito' ? 'exito' : 'alerta'} className={estilos.icono} />
      <div className={estilos.contenido}>
        <p className={estilos.titulo}>{titulo}</p>
        {children}
      </div>
    </div>
  )
}
