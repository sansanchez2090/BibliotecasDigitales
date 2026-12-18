import type { ReactNode } from 'react'
import type { ErrorApi } from '../api'
import { Alerta } from './Alerta'
import { Boton } from './Boton'
import estilos from './Estados.module.css'
import { Icono, type NombreIcono } from './Icono'

/** Estado de carga de una consulta. role="status" lo anuncia sin interrumpir. */
export function EstadoCarga({ texto }: { texto: string }) {
  return (
    <p role="status" className={estilos.carga}>
      <span aria-hidden="true" className={estilos.indicador} />
      {texto}
    </p>
  )
}

/** Error al cargar datos: muestra el mensaje del backend y permite reintentar. */
export function EstadoError({ titulo, error, onReintentar }: { titulo: string; error: ErrorApi; onReintentar: () => void }) {
  return (
    <div className={estilos.error}>
      <Alerta tipo="error" titulo={titulo}>
        <p>{error.mensaje}</p>
      </Alerta>
      <Boton estilo="secundario" onClick={onReintentar}>
        Reintentar
      </Boton>
    </div>
  )
}

interface PropsVacio {
  icono: NombreIcono
  titulo: string
  descripcion: string
  accion?: ReactNode
  /** Nivel del título según la jerarquía de la página. */
  nivel?: 'h2' | 'h3'
}

/** Estado vacío (búsqueda sin resultados, sin reservas). */
export function EstadoVacio({ icono, titulo, descripcion, accion, nivel: Titulo = 'h2' }: PropsVacio) {
  return (
    <div className={estilos.vacio}>
      <Icono nombre={icono} tamano={48} />
      <Titulo className="texto-titulo-2">{titulo}</Titulo>
      <p className={estilos.descripcion}>{descripcion}</p>
      {accion && <div className={estilos.accion}>{accion}</div>}
    </div>
  )
}
