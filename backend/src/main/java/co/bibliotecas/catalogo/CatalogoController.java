package co.bibliotecas.catalogo;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Catálogo público (sin autenticación). */
@RestController
@RequestMapping("/api")
class CatalogoController {

	private final CatalogoService catalogo;

	CatalogoController(CatalogoService catalogo) {
		this.catalogo = catalogo;
	}

	@GetMapping("/libros")
	List<LibroResumenRespuesta> libros(@RequestParam(name = "q", required = false) String q) {
		return catalogo.buscarLibros(q);
	}

	@GetMapping("/libros/{id}")
	LibroDetalleRespuesta libro(@PathVariable Long id) {
		return catalogo.detalleLibro(id);
	}

	@GetMapping("/sedes")
	List<SedeRespuesta> sedes() {
		return catalogo.listarSedes();
	}

}
