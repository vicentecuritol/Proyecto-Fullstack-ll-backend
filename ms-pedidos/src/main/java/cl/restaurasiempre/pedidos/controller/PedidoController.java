package cl.restaurasiempre.pedidos.controller;

import cl.restaurasiempre.pedidos.dto.PedidoDtos.PedidoRequest;
import cl.restaurasiempre.pedidos.dto.PedidoDtos.PedidoResponse;
import cl.restaurasiempre.pedidos.dto.PedidoDtos.UsoServicioResponse;
import cl.restaurasiempre.pedidos.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/pedidos")
@Tag(name = "Pedidos", description = "Pedidos y órdenes de los clientes (requiere token JWT)")
@SecurityRequirement(name = "bearerAuth")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @Operation(summary = "Crear un pedido; consulta precios reales en ms-servicios")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Pedido registrado"),
        @ApiResponse(responseCode = "400", description = "Pedido sin servicios o servicio inexistente"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "503", description = "Microservicio de servicios no disponible")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponse crear(@RequestBody PedidoRequest request, Authentication authentication) {
        String nombreUsuario = authentication.getDetails() != null
                ? authentication.getDetails().toString()
                : authentication.getName();
        return pedidoService.crear(authentication.getName(), nombreUsuario, request);
    }

    @Operation(summary = "Ver mis pedidos")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado de pedidos del usuario"),
        @ApiResponse(responseCode = "401", description = "No autenticado")
    })
    @GetMapping("/mios")
    public List<PedidoResponse> mios(Authentication authentication) {
        return pedidoService.listarDelUsuario(authentication.getName());
    }

    @Operation(summary = "Ver todos los pedidos (ADMIN y VENDEDOR)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado completo de pedidos"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Requiere rol ADMIN o VENDEDOR")
    })
    @GetMapping
    public List<PedidoResponse> todos() {
        return pedidoService.listarTodos();
    }

    @Operation(summary = "Ver detalle de un pedido por id (dueño, VENDEDOR o ADMIN)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pedido encontrado"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Sin permisos para ver este pedido"),
        @ApiResponse(responseCode = "404", description = "Pedido no encontrado")
    })
    @GetMapping("/{id}")
    public PedidoResponse obtener(@PathVariable Long id, Authentication authentication) {
        boolean puedeVerTodos = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()) || "ROLE_VENDEDOR".equals(a.getAuthority()));
        return pedidoService.obtenerPorId(id, authentication.getName(), puedeVerTodos);
    }

    @Operation(summary = "Verificar si un servicio tiene pedidos asociados (uso interno / ADMIN)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Estado de uso del servicio"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Requiere rol ADMIN")
    })
    @GetMapping("/servicios/{servicioId}/en-uso")
    public UsoServicioResponse servicioEnUso(@PathVariable Long servicioId) {
        return new UsoServicioResponse(pedidoService.servicioEnUso(servicioId));
    }
}
