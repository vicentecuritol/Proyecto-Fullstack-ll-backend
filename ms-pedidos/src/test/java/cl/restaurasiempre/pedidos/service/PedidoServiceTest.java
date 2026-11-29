package cl.restaurasiempre.pedidos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import cl.restaurasiempre.pedidos.client.ServiciosClient;
import cl.restaurasiempre.pedidos.dto.PedidoDtos.ItemRequest;
import cl.restaurasiempre.pedidos.dto.PedidoDtos.PedidoRequest;
import cl.restaurasiempre.pedidos.dto.PedidoDtos.PedidoResponse;
import cl.restaurasiempre.pedidos.dto.PedidoDtos.ServicioExternoDto;
import cl.restaurasiempre.pedidos.model.Pedido;
import cl.restaurasiempre.pedidos.repository.DetallePedidoRepository;
import cl.restaurasiempre.pedidos.repository.PedidoRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private DetallePedidoRepository detallePedidoRepository;

    @Mock
    private ServiciosClient serviciosClient;

    @InjectMocks
    private PedidoService pedidoService;

    @Test
    void crear_calculaTotalConPreciosDeMsServicios() {
        when(serviciosClient.obtenerServicio(1L))
                .thenReturn(new ServicioExternoDto(1L, "Cambio de Pantalla", 35000));
        when(serviciosClient.obtenerServicio(2L))
                .thenReturn(new ServicioExternoDto(2L, "Mantenimiento Preventivo", 20000));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(inv -> {
            Pedido p = inv.getArgument(0);
            p.setId(10L);
            return p;
        });

        PedidoRequest req = new PedidoRequest(List.of(
                new ItemRequest(1L, 2),
                new ItemRequest(2L, 1)
        ));

        PedidoResponse res = pedidoService.crear("cliente@duoc.cl", "Cliente de prueba", req);

        assertEquals(10L, res.id());
        assertEquals(90000, res.total());
        assertEquals(2, res.items().size());
        assertEquals("Cliente de prueba", res.cliente());
    }

    @Test
    void crear_sinItems_lanza400() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> pedidoService.crear("cliente@duoc.cl", "Cliente", new PedidoRequest(List.of())));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void obtenerPorId_clienteDueno_retornaPedido() {
        Pedido pedido = pedidoEjemplo(5L, "cliente@duoc.cl", "Cliente");
        when(pedidoRepository.findById(5L)).thenReturn(Optional.of(pedido));

        PedidoResponse res = pedidoService.obtenerPorId(5L, "cliente@duoc.cl", false);

        assertEquals(5L, res.id());
        assertEquals("cliente@duoc.cl", res.correoCliente());
    }

    @Test
    void obtenerPorId_clienteAjeno_lanza403() {
        Pedido pedido = pedidoEjemplo(5L, "otro@duoc.cl", "Otro");
        when(pedidoRepository.findById(5L)).thenReturn(Optional.of(pedido));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> pedidoService.obtenerPorId(5L, "cliente@duoc.cl", false));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    void obtenerPorId_vendedorOAdmin_permiteVerPedidoAjeno() {
        Pedido pedido = pedidoEjemplo(5L, "cliente@duoc.cl", "Cliente");
        when(pedidoRepository.findById(5L)).thenReturn(Optional.of(pedido));

        PedidoResponse res = pedidoService.obtenerPorId(5L, "vendedor@duoc.cl", true);

        assertEquals(5L, res.id());
        assertEquals("Cliente", res.cliente());
    }

    @Test
    void obtenerPorId_inexistente_lanza404() {
        when(pedidoRepository.findById(999L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> pedidoService.obtenerPorId(999L, "admin@duoc.cl", true));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    private Pedido pedidoEjemplo(Long id, String correo, String nombre) {
        Pedido p = new Pedido();
        p.setId(id);
        p.setUsuarioCorreo(correo);
        p.setUsuarioNombre(nombre);
        p.setFecha(LocalDateTime.now());
        p.setTotal(35000);
        return p;
    }
}
