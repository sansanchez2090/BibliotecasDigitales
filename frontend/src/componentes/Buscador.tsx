import { useId, useState, type FormEvent } from 'react'
import { Boton } from './Boton'
import estilos from './Buscador.module.css'
import { Icono } from './Icono'

interface Props {
  valorInicial: string
  onBuscar: (texto: string) => void
}

/** Búsqueda por título o autor (componente «Buscador»). */
export function Buscador({ valorInicial, onBuscar }: Props) {
  const [texto, setTexto] = useState(valorInicial)
  const id = useId()

  function enviar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault()
    onBuscar(texto.trim())
  }

  return (
    <search>
      <form className={estilos.formulario} onSubmit={enviar}>
        <label htmlFor={id} className={estilos.etiqueta}>
          Buscar por título o autor
        </label>
        <div className={estilos.fila}>
          <div className={estilos.control}>
            <Icono nombre="buscar" />
            <input
              id={id}
              name="q"
              type="search"
              className={estilos.entrada}
              value={texto}
              onChange={(e) => setTexto(e.target.value)}
              placeholder="Ej.: García Márquez"
              autoComplete="off"
              autoCorrect="off"
              autoCapitalize="none"
              spellCheck={false}
              enterKeyHint="search"
            />
          </div>
          <Boton type="submit" className={estilos.boton}>
            Buscar
          </Boton>
        </div>
      </form>
    </search>
  )
}
