package cl.restaurasiempre.servicios.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.restaurasiempre.servicios.client.PedidosClient;
import cl.restaurasiempre.servicios.dto.ServicioDtos.ServicioRequest;
import cl.restaurasiempre.servicios.model.Servicio;
import cl.restaurasiempre.servicios.repository.ServicioRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class ServicioServiceTest {

    @Mock
    private ServicioRepository servicioRepository;

    @Mock
    private PedidosClient pedidosClient;

    @InjectMocks
    private ServicioService servicioService;

    @Test
    void crear_valido_guardaYRetornaServicio() {
        ServicioRequest req = new ServicioRequest("Cambio de Pantalla", "Pantalla nueva", 35000, "/img/pantalla.jpeg", true);
        when(servicioRepository.save(any(Servicio.class))).thenAnswer(inv -> {
            Servicio s = inv.getArgument(0);
            s.setId(1L);
            return s;
        });

        Servicio guardado = servicioService.crear(req);

        assertEquals(1L, guardado.getId());
        assertEquals("Cambio de Pantalla", guardado.getNombre());
        assertEquals(35000, guardado.getPrecio());
    }

    @Test
    void crear_precioInvalido_lanza400() {
        ServicioRequest req = new ServicioRequest("Cambio de Pantalla", "Desc", 0, "", false);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> servicioService.crear(req));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void obtener_inexistente_lanza404() {
        when(servicioRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> servicioService.obtener(99L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void eliminar_sinPedidosAsociados_eliminaServicio() {
        Servicio servicio = new Servicio("Limpieza", "Limpieza interna", 15000, "", false);
        servicio.setId(2L);
        when(servicioRepository.findById(2L)).thenReturn(Optional.of(servicio));
        when(pedidosClient.servicioTienePedidos(2L, "Bearer tok")).thenReturn(false);

        servicioService.eliminar(2L, "Bearer tok");

        verify(servicioRepository).delete(servicio);
    }

    @Test
    void eliminar_conPedidosAsociados_lanza409() {
        Servicio servicio = new Servicio("Cambio de Pantalla", "Pantalla", 35000, "", true);
        servicio.setId(1L);
        when(servicioRepository.findById(1L)).thenReturn(Optional.of(servicio));
        when(pedidosClient.servicioTienePedidos(1L, "Bearer tok")).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> servicioService.eliminar(1L, "Bearer tok"));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }
}
