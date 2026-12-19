import { useEffect, useId, useRef, type ReactNode, type SyntheticEvent } from 'react'
import { Boton } from './Boton'
import estilos from './DialogoConfirmacion.module.css'

interface Props {
  abierto: boolean
  titulo: string
  children: ReactNode
  textoConfirmar: string
  textoConfirmando: string
  textoCancelar: string
  onConfirmar: () => void
  /** Se llama al cerrar sin confirmar (botón seguro o tecla Esc). */
  onCerrar: () => void
  enCurso: boolean
}

/**
 * Confirmación de una acción destructiva con el <dialog> nativo (showModal):
 * el navegador vuelve inerte el resto de la página, atrapa el foco y cierra con Esc.
 * El foco inicial va a la acción segura.
 */
export function DialogoConfirmacion({
  abierto,
  titulo,
  children,
  textoConfirmar,
  textoConfirmando,
  textoCancelar,
  onConfirmar,
  onCerrar,
  enCurso,
}: Props) {
  const dialogo = useRef<HTMLDialogElement>(null)
  const botonSeguro = useRef<HTMLButtonElement>(null)
  const idTitulo = useId()

  useEffect(() => {
    const elemento = dialogo.current
    if (!elemento) return
    if (abierto && !elemento.open) {
      elemento.showModal()
      botonSeguro.current?.focus()
    } else if (!abierto && elemento.open) {
      elemento.close()
    }
  }, [abierto])

  // Esc dispara «cancel»: mientras se cancela la reserva no se permite cerrar.
  function alCancelar(evento: SyntheticEvent<HTMLDialogElement>) {
    evento.preventDefault()
    if (!enCurso) onCerrar()
  }

  return (
    <dialog ref={dialogo} aria-labelledby={idTitulo} className={estilos.dialogo} onCancel={alCancelar}>
      <h1 id={idTitulo} className={estilos.titulo}>
        {titulo}
      </h1>
      <div className={estilos.cuerpo}>{children}</div>
      <div className={estilos.acciones}>
        <Boton ref={botonSeguro} estilo="secundario" onClick={onCerrar} disabled={enCurso}>
          {textoCancelar}
        </Boton>
        <Boton estilo="peligro" onClick={onConfirmar} enCurso={enCurso} textoEnCurso={textoConfirmando}>
          {textoConfirmar}
        </Boton>
      </div>
    </dialog>
  )
}
