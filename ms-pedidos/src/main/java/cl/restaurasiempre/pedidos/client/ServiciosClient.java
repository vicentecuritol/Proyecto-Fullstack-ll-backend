package cl.restaurasiempre.pedidos.client;

import cl.restaurasiempre.pedidos.dto.PedidoDtos.ServicioExternoDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

/** Cliente HTTP hacia ms-servicios para obtener nombre y precio real de cada servicio. */
@Component
public class ServiciosClient {

    private final RestClient restClient;

    public ServiciosClient(@Value("${ms.servicios.url}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    public ServicioExternoDto obtenerServicio(Long servicioId) {
        try {
            ServicioExternoDto servicio = restClient.get()
                    .uri("/api/v1/servicios/{id}", servicioId)
                    .retrieve()
                    .body(ServicioExternoDto.class);
            if (servicio == null || servicio.precio() == null || servicio.precio() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "El servicio " + servicioId + " no tiene un precio válido");
            }
            return servicio;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El servicio " + servicioId + " no existe");
        } catch (RestClientException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "El microservicio de servicios no está disponible");
        }
    }
}
