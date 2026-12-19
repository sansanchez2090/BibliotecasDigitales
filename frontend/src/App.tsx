import { Route, Routes } from 'react-router'
import { Catalogo } from './paginas/Catalogo'
import { DetalleLibro } from './paginas/DetalleLibro'
import { Login } from './paginas/Login'
import { MisReservas } from './paginas/MisReservas'
import { NoEncontrada } from './paginas/NoEncontrada'
import { Plantilla } from './paginas/Plantilla'
import { Registro } from './paginas/Registro'
import { RequiereSesion } from './paginas/RequiereSesion'

/** Rutas (ver utils/rutas.ts). Catálogo y detalle son públicos; «Mis reservas» requiere sesión. */
export function App() {
  return (
    <Routes>
      <Route element={<Plantilla />}>
        <Route index element={<Catalogo />} />
        <Route path="libros/:id" element={<DetalleLibro />} />
        <Route path="registro" element={<Registro />} />
        <Route path="login" element={<Login />} />
        <Route element={<RequiereSesion />}>
          <Route path="mis-reservas" element={<MisReservas />} />
        </Route>
        <Route path="*" element={<NoEncontrada />} />
      </Route>
    </Routes>
  )
}
