import type { ReactNode } from 'react'
import type { DisponibilidadSede } from '../api'
import { Boton } from './Boton'
import estilos from './FilaSede.module.css'
import { Icono } from './Icono'
import { Insignia } from './Insignia'

interface Props {
  disponibilidad: DisponibilidadSede
  onReservar: () => void
  reservando: boolean
  /** Alerta que se muestra justo debajo de la fila (por ejemplo, el error de la cuarta reserva). */
  aviso?: ReactNode
}

/** Disponibilidad de un libro en una sede (componente «Fila de sede»). */
export function FilaSede({ disponibilidad, onReservar, reservando, aviso }: Props) {
  const { sede, estado, fechaDevolucion } = disponibilidad
  return (
    <li className={estilos.item}>
      <div className={estilos.fila}>
        <div className={estilos.sede}>
          <h3 className={estilos.nombre}>{sede.nombre}</h3>
          <p className={estilos.dato}>
            <Icono nombre="ubicacion" tamano={16} />
            {sede.direccion}
          </p>
          <p className={estilos.dato}>
            <Icono nombre="reloj" tamano={16} />
            {sede.horario}
          </p>
        </div>
        <div className={estilos.acciones}>
          <Insignia estado={estado} fechaDevolucion={fechaDevolucion} />
          {estado === 'DISPONIBLE' && (
            <Boton onClick={onReservar} enCurso={reservando} textoEnCurso="Reservando…">
              Reservar<span className="visualmente-oculto"> en {sede.nombre}</span>
            </Boton>
          )}
        </div>
      </div>
      {aviso}
    </li>
  )
}
