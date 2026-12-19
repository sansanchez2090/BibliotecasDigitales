import { Link } from 'react-router'
import type { Reserva } from '../api'
import { formatearFechaHora } from '../utils/fechas'
import { rutas } from '../utils/rutas'
import { Boton } from './Boton'
import { Icono } from './Icono'
import { Portada } from './Portada'
import estilos from './TarjetaReserva.module.css'

interface Props {
  reserva: Reserva
  onCancelar: () => void
}

/** Reserva activa (componente «Tarjeta de reserva»). El título enlaza al detalle del libro. */
export function TarjetaReserva({ reserva, onCancelar }: Props) {
  const { libro, sede, fechaLimite } = reserva
  return (
    <article className={estilos.tarjeta}>
      <Portada titulo={libro.titulo} tamano="mini" />
      <div className={estilos.datos}>
        <h2 className={estilos.titulo}>
          <Link to={rutas.libro(libro.id)}>{libro.titulo}</Link>
        </h2>
        <p className="texto-secundario">{libro.autor}</p>
        <div className={estilos.detalles}>
          <p className={`${estilos.dato} ${estilos.sede}`}>
            <Icono nombre="ubicacion" tamano={16} />
            {sede.nombre} · {sede.direccion}
          </p>
          <p className={`${estilos.dato} ${estilos.limite}`}>
            <Icono nombre="calendario" tamano={16} />
            Recoger antes del {formatearFechaHora(fechaLimite)}
          </p>
        </div>
      </div>
      <Boton estilo="secundario" onClick={onCancelar}>
        Cancelar reserva<span className="visualmente-oculto"> de «{libro.titulo}»</span>
      </Boton>
    </article>
  )
}
