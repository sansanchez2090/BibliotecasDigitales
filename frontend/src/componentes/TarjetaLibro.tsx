import { Link } from 'react-router'
import type { LibroResumen } from '../api'
import { rutas } from '../utils/rutas'
import { Icono } from './Icono'
import { Portada } from './Portada'
import estilos from './TarjetaLibro.module.css'

function textoDisponibilidad(sedes: number): string {
  if (sedes === 0) return 'Sin ejemplares disponibles ahora'
  return sedes === 1 ? 'Disponible en 1 sede' : `Disponible en ${sedes} sedes`
}

/** Libro del catálogo (componente «Tarjeta de libro»). Toda la tarjeta lleva al detalle. */
export function TarjetaLibro({ libro }: { libro: LibroResumen }) {
  const hay = libro.sedesDisponibles > 0
  return (
    <article className={estilos.tarjeta}>
      <Portada titulo={libro.titulo} tamano="tarjeta" />
      <div className={estilos.contenido}>
        <h3 className={estilos.titulo}>
          <Link to={rutas.libro(libro.id)} className={estilos.enlace}>
            {libro.titulo}
          </Link>
        </h3>
        <p className="texto-secundario">{libro.autor}</p>
        <p className="texto-secundario texto-pequeno">
          {libro.genero} · {libro.anio}
        </p>
        <p className={`${estilos.disponibilidad} ${hay ? estilos.con : estilos.sin}`}>
          <Icono nombre={hay ? 'check' : 'candado'} tamano={16} />
          {textoDisponibilidad(libro.sedesDisponibles)}
        </p>
      </div>
    </article>
  )
}
