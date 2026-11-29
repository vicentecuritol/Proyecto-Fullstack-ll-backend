package cl.restaurasiempre.servicios.dto;

/** Objetos que viajan en las peticiones y respuestas del catalogo de servicios. */
public class ServicioDtos {

    public record ServicioRequest(String nombre, String descripcion, Integer precio, String img, Boolean destacado) {}

    public record UsoServicioResponse(boolean enUso) {}
}
