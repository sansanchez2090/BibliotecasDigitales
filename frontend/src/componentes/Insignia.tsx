import type { EstadoSede } from '../api'
import { formatearFecha } from '../utils/fechas'
import { Icono, type NombreIcono } from './Icono'
import estilos from './Insignia.module.css'

const ICONOS: Record<EstadoSede, NombreIcono> = {
  DISPONIBLE: 'check',
  PRESTADO: 'reloj',
  RESERVADO: 'candado',
}

function textoEstado(estado: EstadoSede, fechaDevolucion: string | null): string {
  if (estado === 'DISPONIBLE') return 'Disponible'
  if (estado === 'PRESTADO') return fechaDevolucion ? `Prestado hasta el ${formatearFecha(fechaDevolucion)}` : 'Prestado'
  return 'Reservado'
}

interface Props {
  estado: EstadoSede
  fechaDevolucion: string | null
}

/** Estado de una sede para un libro: ícono + texto, el color nunca va solo. */
export function Insignia({ estado, fechaDevolucion }: Props) {
  return (
    <span className={`${estilos.insignia} ${estilos[estado]}`}>
      <Icono nombre={ICONOS[estado]} tamano={16} />
      {textoEstado(estado, fechaDevolucion)}
    </span>
  )
}
