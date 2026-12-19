import { useEffect, useRef, useState } from 'react'
import { flushSync } from 'react-dom'
import { useLocation, useNavigate } from 'react-router'
import type { ErrorApi, Reserva } from '../api'
import { Alerta, type TipoAlerta } from '../componentes/Alerta'
import { EnlaceBoton } from '../componentes/Boton'
import { DialogoConfirmacion } from '../componentes/DialogoConfirmacion'
import { EstadoCarga, EstadoError, EstadoVacio } from '../componentes/Estados'
import { TarjetaReserva } from '../componentes/TarjetaReserva'
import { useCancelarReserva, useReservas } from '../hooks/useCatalogo'
import { rutas } from '../utils/rutas'
import estilos from './Paginas.module.css'

/** Aviso que otra página deja al navegar aquí (por ejemplo, «Reserva confirmada»). */
export interface AvisoNavegacion {
  titulo: string
  mensaje: string
}

interface Aviso extends AvisoNavegacion {
  tipo: TipoAlerta
}

const MAXIMO_RESERVAS = 3

function resumen(cantidad: number): string {
  if (cantidad >= MAXIMO_RESERVAS) {
    return `Tienes ${cantidad} reservas activas (el máximo). Recoge cada libro en la sede antes de su fecha límite.`
  }
  const reservas = cantidad === 1 ? '1 reserva activa' : `${cantidad} reservas activas`
  return `Tienes ${reservas} de un máximo de ${MAXIMO_RESERVAS}. Recoge cada libro en la sede antes de su fecha límite.`
}

/** Pantalla 4 (con sesión): reservas activas, fecha límite y cancelación con confirmación. */
export function MisReservas() {
  const consulta = useReservas()
  // Al recargar tras cancelar se mantiene la lista anterior en lugar de volver a «Cargando…».
  const reservas = consulta.datos ?? consulta.ultimosDatos
  const cancelar = useCancelarReserva()
  const ubicacion = useLocation()
  const navegar = useNavigate()
  const [aviso, setAviso] = useState<Aviso | null>(() => {
    const recibido = (ubicacion.state as { aviso?: AvisoNavegacion } | null)?.aviso
    return recibido ? { tipo: 'exito', ...recibido } : null
  })
  const [aCancelar, setACancelar] = useState<Reserva | null>(null)
  const [errorCancelar, setErrorCancelar] = useState<ErrorApi | null>(null)
  const refAviso = useRef<HTMLDivElement>(null)

  // El aviso recibido se muestra una sola vez: se limpia del historial para que no reaparezca al recargar.
  useEffect(() => {
    if ((ubicacion.state as { aviso?: unknown } | null)?.aviso) {
      navegar(ubicacion.pathname, { replace: true, state: null })
    }
  }, [navegar, ubicacion.pathname, ubicacion.state])

  function abrirCancelacion(reserva: Reserva) {
    setErrorCancelar(null)
    setACancelar(reserva)
  }

  async function confirmarCancelacion() {
    if (!aCancelar) return
    const { libro, sede } = aCancelar
    const resultado = await cancelar.ejecutar(aCancelar.id)
    if (!resultado.ok) {
      if (resultado.error.codigo === 'NO_AUTENTICADO') return
      setErrorCancelar(resultado.error)
      // Si ya estaba cancelada o no existe, la lista está desactualizada.
      if (resultado.error.codigo === 'RESERVA_NO_ACTIVA' || resultado.error.codigo === 'NO_ENCONTRADO') consulta.recargar()
      return
    }
    // El botón que abrió el diálogo desaparece de la lista: el foco pasa al aviso de éxito.
    flushSync(() => {
      setACancelar(null)
      setAviso({
        tipo: 'exito',
        titulo: 'Reserva cancelada',
        mensaje: `Cancelaste la reserva de «${libro.titulo}». El ejemplar vuelve a estar disponible en ${sede.nombre}.`,
      })
    })
    refAviso.current?.focus()
    consulta.recargar()
  }

  return (
    <div className={estilos.pagina}>
      <title>Mis reservas · Bibliotecas Bogotá</title>
      <div className={estilos.cabecera}>
        <h1 className="texto-display">Mis reservas</h1>
        {reservas && reservas.length > 0 && <p className="texto-secundario">{resumen(reservas.length)}</p>}
      </div>

      {aviso && (
        <Alerta ref={refAviso} tipo={aviso.tipo} titulo={aviso.titulo} className={estilos.lista}>
          <p>{aviso.mensaje}</p>
        </Alerta>
      )}

      {!reservas && consulta.cargando && <EstadoCarga texto="Cargando tus reservas…" />}
      {!reservas && consulta.error && (
        <EstadoError titulo="No pudimos cargar tus reservas" error={consulta.error} onReintentar={consulta.recargar} />
      )}

      {reservas &&
        (reservas.length === 0 ? (
          <EstadoVacio
            icono="libro"
            titulo="No tienes reservas activas"
            descripcion="Busca un libro en el catálogo y resérvalo en la sede que te quede más cerca."
            accion={
              <EnlaceBoton to={rutas.catalogo} estilo="primario">
                Ir al catálogo
              </EnlaceBoton>
            }
          />
        ) : (
          <ul role="list" className={estilos.lista}>
            {reservas.map((reserva) => (
              <li key={reserva.id}>
                <TarjetaReserva reserva={reserva} onCancelar={() => abrirCancelacion(reserva)} />
              </li>
            ))}
          </ul>
        ))}

      <DialogoConfirmacion
        abierto={aCancelar !== null}
        titulo="¿Cancelar esta reserva?"
        textoCancelar="Conservar reserva"
        textoConfirmar="Cancelar reserva"
        textoConfirmando="Cancelando…"
        enCurso={cancelar.enCurso}
        onConfirmar={confirmarCancelacion}
        onCerrar={() => setACancelar(null)}
      >
        {aCancelar && (
          <p>
            Se liberará el ejemplar de «{aCancelar.libro.titulo}» en {aCancelar.sede.nombre} y otra persona podrá
            reservarlo.
          </p>
        )}
        {errorCancelar && (
          <Alerta tipo="error" titulo="No pudimos cancelar la reserva">
            <p>{errorCancelar.mensaje}</p>
          </Alerta>
        )}
      </DialogoConfirmacion>
    </div>
  )
}
