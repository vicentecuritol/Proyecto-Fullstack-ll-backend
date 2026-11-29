package cl.restaurasiempre.usuarios.dto;

/** Objetos que viajan en las peticiones y respuestas de autenticacion. */
public class AuthDtos {

    public record RegistroRequest(String nombre, String correo, String password) {}

    public record LoginRequest(String correo, String password) {}

    public record AuthResponse(String token, String nombre, String correo, String rol) {}
}
