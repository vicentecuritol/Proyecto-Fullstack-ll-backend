package cl.restaurasiempre.pedidos.service;

import cl.restaurasiempre.pedidos.client.ServiciosClient;
import cl.restaurasiempre.pedidos.dto.PedidoDtos.ItemRequest;
import cl.restaurasiempre.pedidos.dto.PedidoDtos.ItemResponse;
import cl.restaurasiempre.pedidos.dto.PedidoDtos.PedidoRequest;
import cl.restaurasiempre.pedidos.dto.PedidoDtos.PedidoResponse;
import cl.restaurasiempre.pedidos.dto.PedidoDtos.ServicioExternoDto;
import cl.restaurasiempre.pedidos.model.DetallePedido;
import cl.restaurasiempre.pedidos.model.Pedido;
import cl.restaurasiempre.pedidos.repository.DetallePedidoRepository;
import cl.restaurasiempre.pedidos.repository.PedidoRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Logica de negocio de los pedidos. */
@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detallePedidoRepository;
    private final ServiciosClient serviciosClient;

    public PedidoService(PedidoRepository pedidoRepository,
                         DetallePedidoRepository detallePedidoRepository,
                         ServiciosClient serviciosClient) {
        this.pedidoRepository = pedidoRepository;
        this.detallePedidoRepository = detallePedidoRepository;
        this.serviciosClient = serviciosClient;
    }

    /**
     * Crea un pedido para el usuario autenticado.
     * Consulta los precios reales en ms-servicios: nunca se confia en montos del frontend.
     */
    @Transactional
    public PedidoResponse crear(String correo, String nombreUsuario, PedidoRequest request) {
        if (request == null || request.items() == null || request.items().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El pedido no tiene servicios");
        }

        Pedido pedido = new Pedido();
        pedido.setUsuarioCorreo(correo);
        pedido.setUsuarioNombre(nombreUsuario != null && !nombreUsuario.isBlank() ? nombreUsuario : correo);
        pedido.setFecha(LocalDateTime.now());

        int total = 0;
        for (ItemRequest item : request.items()) {
            if (item == null || item.servicioId() == null || item.cantidad() == null || item.cantidad() < 1) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Cada servicio necesita una cantidad de al menos 1");
            }
            ServicioExternoDto servicio = serviciosClient.obtenerServicio(item.servicioId());

            DetallePedido detalle = new DetallePedido();
            detalle.setPedido(pedido);
            detalle.setServicioId(servicio.id());
            detalle.setServicioNombre(servicio.nombre());
            detalle.setCantidad(item.cantidad());
            detalle.setPrecioUnitario(servicio.precio());
            pedido.getDetalles().add(detalle);

            total += servicio.precio() * item.cantidad();
        }
        pedido.setTotal(total);

        pedidoRepository.save(pedido);
        return aRespuesta(pedido);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarDelUsuario(String correo) {
        return pedidoRepository.findByUsuarioCorreoOrderByFechaDesc(correo)
                .stream().map(this::aRespuesta).toList();
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarTodos() {
        return pedidoRepository.findAllByOrderByFechaDesc()
                .stream().map(this::aRespuesta).toList();
    }

    @Transactional(readOnly = true)
    public PedidoResponse obtenerPorId(Long id, String correo, boolean puedeVerTodos) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));
        if (!puedeVerTodos && !pedido.getUsuarioCorreo().equalsIgnoreCase(correo)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tienes permisos para ver este pedido");
        }
        return aRespuesta(pedido);
    }

    @Transactional(readOnly = true)
    public boolean servicioEnUso(Long servicioId) {
        return detallePedidoRepository.existsByServicioId(servicioId);
    }

    private PedidoResponse aRespuesta(Pedido pedido) {
        List<ItemResponse> items = pedido.getDetalles().stream()
                .map(d -> new ItemResponse(
                        d.getServicioId(),
                        d.getServicioNombre(),
                        d.getCantidad(),
                        d.getPrecioUnitario(),
                        d.getCantidad() * d.getPrecioUnitario()))
                .toList();
        return new PedidoResponse(pedido.getId(), pedido.getFecha(), pedido.getTotal(),
                pedido.getUsuarioNombre(), pedido.getUsuarioCorreo(), items);
    }
}
