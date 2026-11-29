package cl.restaurasiempre.pedidos.dto;

import java.time.LocalDateTime;
import java.util.List;

/** Objetos que viajan en las peticiones, respuestas y comunicacion con ms-servicios. */
public class PedidoDtos {

    public record ItemRequest(Long servicioId, Integer cantidad) {}

    public record PedidoRequest(List<ItemRequest> items) {}

    public record ItemResponse(Long servicioId, String nombre, int cantidad, int precioUnitario, int subtotal) {}

    public record PedidoResponse(Long id, LocalDateTime fecha, int total, String cliente, String correoCliente, List<ItemResponse> items) {}

    public record ServicioExternoDto(Long id, String nombre, Integer precio) {}

    public record UsoServicioResponse(boolean enUso) {}
}
