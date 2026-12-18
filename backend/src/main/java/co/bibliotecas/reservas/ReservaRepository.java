package co.bibliotecas.reservas;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

interface ReservaRepository extends JpaRepository<Reserva, Long> {

	List<Reserva> findByUsuarioIdAndEstado(Long usuarioId, EstadoReserva estado);

	List<Reserva> findByUsuarioIdAndEstadoOrderByFechaLimiteAscIdAsc(Long usuarioId, EstadoReserva estado);

	Optional<Reserva> findByIdAndUsuarioId(Long id, Long usuarioId);

}
