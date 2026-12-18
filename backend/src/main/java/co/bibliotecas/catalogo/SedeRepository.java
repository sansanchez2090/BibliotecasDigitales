package co.bibliotecas.catalogo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

interface SedeRepository extends JpaRepository<Sede, Long> {

	List<Sede> findAllByOrderByNombreAscIdAsc();

}
