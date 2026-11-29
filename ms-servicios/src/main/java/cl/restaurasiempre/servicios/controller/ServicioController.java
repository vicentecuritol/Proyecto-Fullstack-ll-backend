package cl.restaurasiempre.servicios.controller;

import cl.restaurasiempre.servicios.dto.ServicioDtos.ServicioRequest;
import cl.restaurasiempre.servicios.model.Servicio;
import cl.restaurasiempre.servicios.service.ServicioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/servicios")
@Tag(name = "Servicios", description = "CRUD de servicios. Leer es público; crear, editar y eliminar es solo para ADMIN")
public class ServicioController {

    private final ServicioService servicioService;

    public ServicioController(ServicioService servicioService) {
        this.servicioService = servicioService;
    }

    @Operation(summary = "Listar todos los servicios (público)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado de servicios obtenido")
    })
    @GetMapping
    public List<Servicio> listar() {
        return servicioService.listar();
    }

    @Operation(summary = "Obtener un servicio por id (público)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Servicio encontrado"),
        @ApiResponse(responseCode = "404", description = "Servicio no encontrado")
    })
    @GetMapping("/{id}")
    public Servicio obtener(@PathVariable Long id) {
        return servicioService.obtener(id);
    }

    @Operation(summary = "Crear un servicio (ADMIN)", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Servicio creado"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Requiere rol ADMIN")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Servicio crear(@RequestBody ServicioRequest request) {
        return servicioService.crear(request);
    }

    @Operation(summary = "Actualizar un servicio (ADMIN)", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Servicio actualizado"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Requiere rol ADMIN"),
        @ApiResponse(responseCode = "404", description = "Servicio no encontrado")
    })
    @PutMapping("/{id}")
    public Servicio actualizar(@PathVariable Long id, @RequestBody ServicioRequest request) {
        return servicioService.actualizar(id, request);
    }

    @Operation(summary = "Eliminar un servicio (ADMIN)", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Servicio eliminado"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Requiere rol ADMIN"),
        @ApiResponse(responseCode = "404", description = "Servicio no encontrado"),
        @ApiResponse(responseCode = "409", description = "Conflicto: el servicio tiene pedidos asociados"),
        @ApiResponse(responseCode = "503", description = "Microservicio de pedidos no disponible")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id,
                         @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        servicioService.eliminar(id, authorization);
    }
}
