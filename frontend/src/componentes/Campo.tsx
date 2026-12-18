import { useId, type InputHTMLAttributes, type Ref } from 'react'
import estilos from './Campo.module.css'
import { Icono } from './Icono'

interface Props extends Omit<InputHTMLAttributes<HTMLInputElement>, 'id'> {
  etiqueta: string
  /** Ayuda persistente bajo la etiqueta (no se usa el placeholder como etiqueta). */
  ayuda?: string
  /** Mensaje de error; solo se pasa después de que la persona interactúa o envía. */
  error?: string
  ref?: Ref<HTMLInputElement>
}

/** Campo de formulario con etiqueta visible, ayuda y error asociados (componente «Campo de formulario»). */
export function Campo({ etiqueta, ayuda, error, ref, ...entrada }: Props) {
  const id = useId()
  const idAyuda = `${id}-ayuda`
  const idError = `${id}-error`
  const descripciones = [ayuda && idAyuda, error && idError].filter(Boolean).join(' ') || undefined

  return (
    <div className={estilos.campo}>
      <label htmlFor={id} className={estilos.etiqueta}>
        {etiqueta}
      </label>
      {ayuda && (
        <p id={idAyuda} className={estilos.ayuda}>
          {ayuda}
        </p>
      )}
      <input
        ref={ref}
        id={id}
        className={estilos.control}
        aria-describedby={descripciones}
        aria-invalid={error ? true : undefined}
        {...entrada}
      />
      {error && (
        <p id={idError} className={estilos.error}>
          <Icono nombre="alerta" tamano={16} />
          {error}
        </p>
      )}
    </div>
  )
}
