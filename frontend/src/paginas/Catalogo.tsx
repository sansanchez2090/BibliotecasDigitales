import { useSearchParams } from 'react-router'
import { Buscador } from '../componentes/Buscador'
import { EnlaceBoton } from '../componentes/Boton'
import { EstadoCarga, EstadoError, EstadoVacio } from '../componentes/Estados'
import { TarjetaLibro } from '../componentes/TarjetaLibro'
import { useLibros } from '../hooks/useCatalogo'
import { rutas } from '../utils/rutas'
import estilos from './Paginas.module.css'

/** Pantalla 1 (pública): catálogo con búsqueda por título o autor. */
export function Catalogo() {
  const [parametros, setParametros] = useSearchParams()
  const q = parametros.get('q')?.trim() ?? ''
  const { datos: libros, error, cargando, recargar } = useLibros(q)

  function buscar(texto: string) {
    setParametros(texto ? { q: texto } : {})
  }

  return (
    <div className={estilos.pagina}>
      <title>{q ? `«${q}» · Catálogo · Bibliotecas Bogotá` : 'Catálogo · Bibliotecas Bogotá'}</title>
      <div className={estilos.cabecera}>
        <h1 className="texto-display">Catálogo</h1>
        <p className="texto-secundario">Busca entre los libros de las seis sedes de la red y resérvalo para recogerlo.</p>
      </div>

      {/* key: si la búsqueda cambia con atrás/adelante, el campo muestra el texto de la URL. */}
      <Buscador key={q} valorInicial={q} onBuscar={buscar} />

      {/* Región viva siempre presente: anuncia cuántos resultados hay al terminar cada búsqueda. */}
      <p role="status" className="visualmente-oculto">
        {libros && q ? `${libros.length} ${libros.length === 1 ? 'libro encontrado' : 'libros encontrados'}` : ''}
      </p>

      <section className={estilos.seccion} aria-labelledby="titulo-resultados">
        {cargando && <EstadoCarga texto="Cargando libros…" />}
        {error && <EstadoError titulo="No pudimos cargar el catálogo" error={error} onReintentar={recargar} />}
        {libros && (
          <>
            <h2 id="titulo-resultados" className="texto-titulo-3">
              {q ? `Resultados para «${q}» (${libros.length})` : `Todos los libros (${libros.length})`}
            </h2>
            {libros.length === 0 ? (
              <EstadoVacio
                nivel="h3"
                icono="buscar"
                titulo={q ? `No encontramos libros para «${q}»` : 'El catálogo está vacío'}
                descripcion="Revisa cómo lo escribiste o busca por otro título o autor. No importan las mayúsculas ni las tildes."
                accion={
                  q && (
                    <EnlaceBoton to={rutas.catalogo} estilo="texto">
                      Ver todo el catálogo
                    </EnlaceBoton>
                  )
                }
              />
            ) : (
              <ul role="list" className={estilos.cuadricula}>
                {libros.map((libro) => (
                  <li key={libro.id}>
                    <TarjetaLibro libro={libro} />
                  </li>
                ))}
              </ul>
            )}
          </>
        )}
      </section>
    </div>
  )
}
