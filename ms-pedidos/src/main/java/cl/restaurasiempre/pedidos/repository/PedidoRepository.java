package cl.restaurasiempre.pedidos.repository;

import cl.restaurasiempre.pedidos.model.Pedido;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByUsuarioCorreoOrderByFechaDesc(String usuarioCorreo);

    List<Pedido> findAllByOrderByFechaDesc();
}
