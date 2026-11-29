package cl.restaurasiempre.servicios.service;

import cl.restaurasiempre.servicios.client.PedidosClient;
import cl.restaurasiempre.servicios.dto.ServicioDtos.ServicioRequest;
import cl.restaurasiempre.servicios.model.Servicio;
import cl.restaurasiempre.servicios.repository.ServicioRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** CRUD de servicios con validacion de integridad referencial entre microservicios. */
@Service
public class ServicioService {

    private final ServicioRepository servicioRepository;
    private final PedidosClient pedidosClient;

    public ServicioService(ServicioRepository servicioRepository, PedidosClient pedidosClient) {
        this.servicioRepository = servicioRepository;
        this.pedidosClient = pedidosClient;
    }

    public List<Servicio> listar() {
        return servicioRepository.findAll(Sort.by("id"));
    }

    public Servicio obtener(Long id) {
        return servicioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado"));
    }

    public Servicio crear(ServicioRequest request) {
        Servicio servicio = new Servicio();
        copiarDatos(servicio, request);
        return servicioRepository.save(servicio);
    }

    public Servicio actualizar(Long id, ServicioRequest request) {
        Servicio servicio = obtener(id);
        copiarDatos(servicio, request);
        return servicioRepository.save(servicio);
    }

    public void eliminar(Long id, String authorizationHeader) {
        Servicio servicio = obtener(id);
        if (pedidosClient.servicioTienePedidos(id, authorizationHeader)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar: el servicio ya tiene pedidos asociados");
        }
        servicioRepository.delete(servicio);
    }

    private void copiarDatos(Servicio servicio, ServicioRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Datos de solicitud requeridos");
        }
        if (request.nombre() == null || request.nombre().trim().length() < 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre debe tener al menos 2 caracteres");
        }
        if (request.precio() == null || request.precio() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El precio debe ser mayor a 0");
        }
        servicio.setNombre(request.nombre().trim());
        servicio.setDescripcion(request.descripcion() == null ? "" : request.descripcion().trim());
        servicio.setPrecio(request.precio());
        servicio.setImg(request.img() == null ? "" : request.img().trim());
        servicio.setDestacado(Boolean.TRUE.equals(request.destacado()));
    }
}
