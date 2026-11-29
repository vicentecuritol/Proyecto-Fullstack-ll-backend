package cl.restaurasiempre.servicios.client;

import cl.restaurasiempre.servicios.dto.ServicioDtos.UsoServicioResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

/** Cliente HTTP hacia ms-pedidos para validar si un servicio ya tiene pedidos asociados. */
@Component
public class PedidosClient {

    private final RestClient restClient;

    public PedidosClient(@Value("${ms.pedidos.url}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    public boolean servicioTienePedidos(Long servicioId, String authorizationHeader) {
        try {
            RestClient.RequestHeadersSpec<?> req = restClient.get()
                    .uri("/api/v1/pedidos/servicios/{id}/en-uso", servicioId);
            if (authorizationHeader != null && !authorizationHeader.isBlank()) {
                req = req.header(HttpHeaders.AUTHORIZATION, authorizationHeader);
            }
            UsoServicioResponse resp = req.retrieve().body(UsoServicioResponse.class);
            return resp != null && resp.enUso();
        } catch (RestClientException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo validar pedidos asociados: el microservicio de pedidos no está disponible");
        }
    }
}
