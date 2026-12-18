import { useState } from 'react'
import { Link, useLocation, useNavigate, useParams } from 'react-router'
import type { CodigoError, Sede } from '../api'
import { Alerta } from '../componentes/Alerta'
import { EnlaceBoton } from '../componentes/Boton'
import { EstadoCarga, EstadoError, EstadoVacio } from '../componentes/Estados'
import { FilaSede } from '../componentes/FilaSede'
import { Portada } from '../componentes/Portada'
import { useSesion } from '../hooks/sesion/useSesion'
import { useLibro, useReservar } from '../hooks/useCatalogo'
import { formatearFechaHora } from '../utils/fechas'
import { conVolver, rutas } from '../utils/rutas'
import estilos from './DetalleLibro.module.css'
import comunes from './Paginas.module.css'
import type { AvisoNavegacion } from './MisReservas'

interface ErrorReserva {
  sedeId: number
  sedeNombre: string
  codigo: string
  mensaje: string
}

/** Códigos con los que tiene sentido ofrecer ir a «Mis reservas». */
const REMITEN_A_MIS_RESERVAS: readonly CodigoError[] = ['LIMITE_RESERVAS', 'RESERVA_DUPLICADA']

/** Pantalla 2 (pública): sinopsis y disponibilidad por sede; reservar requiere sesión. */
export function DetalleLibro() {
  const { id } = useParams()
  // key: al pasar de un libro a otro se descarta el estado (errores, reserva en curso) del anterior.
  return <ContenidoLibro key={id} libroId={Number(id)} />
}

function ContenidoLibro({ libroId }: { libroId: number }) {
  const consulta = useLibro(libroId)
  // Al recargar la disponibilidad se mantiene el libro en pantalla en lugar de volver a «Cargando…».
  const libro = consulta.datos ?? (consulta.ultimosDatos?.id === libroId ? consulta.ultimosDatos : undefined)
  const { estado } = useSesion()
  const navegar = useNavigate()
  const { pathname } = useLocation()
  const reservar = useReservar()
  const [sedeEnCurso, setSedeEnCurso] = useState<number | null>(null)
  const [errorReserva, setErrorReserva] = useState<ErrorReserva | null>(null)

  async function alReservar(sede: Sede) {
    if (estado.tipo !== 'autenticada') {
      navegar(conVolver(rutas.login, pathname))
      return
    }
    setErrorReserva(null)
    setSedeEnCurso(sede.id)
    const resultado = await reservar.ejecutar({ libroId, sedeId: sede.id })
    setSedeEnCurso(null)

    if (resultado.ok) {
      const { libro: reservado, sede: enSede, fechaLimite } = resultado.valor
      const aviso: AvisoNavegacion = {
        titulo: 'Reserva confirmada',
        mensaje: `Reservaste «${reservado.titulo}» en ${enSede.nombre}. Recógelo antes del ${formatearFechaHora(fechaLimite)}.`,
      }
      navegar(rutas.misReservas, { state: { aviso } })
      return
    }
    // NO_AUTENTICADO ya cerró la sesión y llevó al login (ver ProveedorSesion).
    if (resultado.error.codigo === 'NO_AUTENTICADO') return
    setErrorReserva({
      sedeId: sede.id,
      sedeNombre: sede.nombre,
      codigo: resultado.error.codigo,
      mensaje: resultado.error.mensaje,
    })
    // Alguien reservó primero: se actualiza la disponibilidad.
    if (resultado.error.codigo === 'SIN_EJEMPLAR_DISPONIBLE') consulta.recargar()
  }

  const volverAlCatalogo = (
    <EnlaceBoton to={rutas.catalogo} estilo="texto">
      ← Volver al catálogo
    </EnlaceBoton>
  )

  if (!Number.isInteger(libroId) || libroId <= 0 || consulta.error?.codigo === 'NO_ENCONTRADO') {
    return (
      <div className={comunes.pagina}>
        <title>Libro no encontrado · Bibliotecas Bogotá</title>
        <EstadoVacio
          icono="libro"
          titulo="No encontramos este libro"
          descripcion="Puede que el enlace esté incompleto. Búscalo en el catálogo por título o autor."
          accion={
            <EnlaceBoton to={rutas.catalogo} estilo="primario">
              Ir al catálogo
            </EnlaceBoton>
          }
        />
      </div>
    )
  }

  if (!libro) {
    return (
      <div className={comunes.pagina}>
        <title>Libro · Bibliotecas Bogotá</title>
        <div>{volverAlCatalogo}</div>
        {consulta.error ? (
          <EstadoError titulo="No pudimos cargar el libro" error={consulta.error} onReintentar={consulta.recargar} />
        ) : (
          <EstadoCarga texto="Cargando libro…" />
        )}
      </div>
    )
  }

  return (
    <div className={comunes.pagina}>
      <title>{`${libro.titulo} · Bibliotecas Bogotá`}</title>
      <div>{volverAlCatalogo}</div>
      <article className={estilos.libro}>
        <div className={estilos.portada}>
          <Portada titulo={libro.titulo} tamano="grande" />
        </div>
        <div className={estilos.columna}>
          <div className={estilos.ficha}>
            <h1 className="texto-display">{libro.titulo}</h1>
            <p className="texto-titulo-3 texto-secundario">{libro.autor}</p>
            <p className="texto-secundario">
              {libro.genero} · {libro.anio} · {libro.paginas} páginas
            </p>
          </div>

          <section className={estilos.sinopsis} aria-labelledby="titulo-sinopsis">
            <h2 id="titulo-sinopsis" className="texto-titulo-2">
              Sinopsis
            </h2>
            <p>{libro.sinopsis}</p>
          </section>

          <section className={estilos.disponibilidad} aria-labelledby="titulo-disponibilidad">
            <h2 id="titulo-disponibilidad" className="texto-titulo-2">
              Disponibilidad por sede
            </h2>
            {libro.disponibilidad.length === 0 ? (
              <p className="texto-secundario">Ninguna sede tiene ejemplares de este libro por ahora.</p>
            ) : (
              <>
                <p className="texto-secundario">Elige una sede para reservar. Tendrás 48 horas para recogerlo.</p>
                <ul role="list" className={estilos.sedes}>
                  {libro.disponibilidad.map((item) => (
                    <FilaSede
                      key={item.sede.id}
                      disponibilidad={item}
                      reservando={sedeEnCurso === item.sede.id}
                      onReservar={() => alReservar(item.sede)}
                      aviso={
                        errorReserva?.sedeId === item.sede.id && (
                          <div className={estilos.alertaSede}>
                            <Alerta tipo="error" titulo={`No pudimos reservar en ${errorReserva.sedeNombre}`}>
                              <p>{errorReserva.mensaje}</p>
                            </Alerta>
                            {(REMITEN_A_MIS_RESERVAS as readonly string[]).includes(errorReserva.codigo) && (
                              <Link to={rutas.misReservas}>Ir a Mis reservas</Link>
                            )}
                          </div>
                        )
                      }
                    />
                  ))}
                </ul>
              </>
            )}
          </section>
        </div>
      </article>
    </div>
  )
}
