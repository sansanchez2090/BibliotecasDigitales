import estilos from './Portada.module.css'

/** Inicial del título sin artículos: «El amor…» → «A». */
function inicial(titulo: string): string {
  const sinArticulo = titulo.replace(/^(el|la|los|las|un|una)\s+/i, '')
  return (sinArticulo[0] ?? titulo[0] ?? '?').toUpperCase()
}

interface Props {
  titulo: string
  tamano: 'tarjeta' | 'mini' | 'grande'
}

/** Portada tipográfica: los datos no traen imágenes. Es decorativa (el título ya está en el texto). */
export function Portada({ titulo, tamano }: Props) {
  return (
    <div aria-hidden="true" className={`${estilos.portada} ${estilos[tamano]}`}>
      {inicial(titulo)}
    </div>
  )
}
