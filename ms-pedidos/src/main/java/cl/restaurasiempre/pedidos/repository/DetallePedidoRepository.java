package cl.restaurasiempre.pedidos.repository;

import cl.restaurasiempre.pedidos.model.DetallePedido;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Long> {

    boolean existsByServicioId(Long servicioId);
}
