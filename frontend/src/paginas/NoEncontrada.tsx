import { EnlaceBoton } from '../componentes/Boton'
import { EstadoVacio } from '../componentes/Estados'
import { rutas } from '../utils/rutas'

export function NoEncontrada() {
  return (
    <>
      <title>Página no encontrada · Bibliotecas Bogotá</title>
      <h1 className="visualmente-oculto">Página no encontrada</h1>
      <EstadoVacio
        icono="buscar"
        titulo="Esta página no existe"
        descripcion="Puede que el enlace esté mal escrito o que la página se haya movido."
        accion={
          <EnlaceBoton to={rutas.catalogo} estilo="primario">
            Ir al catálogo
          </EnlaceBoton>
        }
      />
    </>
  )
}
