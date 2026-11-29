package cl.restaurasiempre.usuarios.service;

import cl.restaurasiempre.usuarios.dto.AuthDtos.AuthResponse;
import cl.restaurasiempre.usuarios.dto.AuthDtos.LoginRequest;
import cl.restaurasiempre.usuarios.dto.AuthDtos.RegistroRequest;
import cl.restaurasiempre.usuarios.model.Usuario;
import cl.restaurasiempre.usuarios.repository.UsuarioRepository;
import cl.restaurasiempre.usuarios.security.JwtService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** Logica de negocio de registro, login y renovacion de token. */
@Service
public class AuthService {

    private static final List<String> DOMINIOS_PERMITIDOS = List.of("duoc.cl", "profesor.duoc.cl", "gmail.com");

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse registrar(RegistroRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Datos de solicitud requeridos");
        }
        String nombre = request.nombre() == null ? "" : request.nombre().trim();
        String correo = limpiarCorreo(request.correo());
        String password = request.password() == null ? "" : request.password();

        if (nombre.length() < 2 || nombre.length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre debe tener entre 2 y 100 caracteres");
        }
        if (!correoValido(correo)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El correo debe terminar en: @duoc.cl, @profesor.duoc.cl o @gmail.com");
        }
        if (password.length() < 4 || password.length() > 10) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña debe tener entre 4 y 10 caracteres");
        }
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una cuenta con ese correo");
        }

        // Todo registro nuevo es CLIENTE; ADMIN y VENDEDOR no se pueden elegir desde la API
        Usuario usuario = new Usuario(nombre, correo, passwordEncoder.encode(password), "CLIENTE");
        usuarioRepository.save(usuario);
        return respuesta(usuario);
    }

    public AuthResponse login(LoginRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Datos de solicitud requeridos");
        }
        String correo = limpiarCorreo(request.correo());
        String password = request.password() == null ? "" : request.password();

        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos"));

        if (!passwordEncoder.matches(password, usuario.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos");
        }
        return respuesta(usuario);
    }

    /** Entrega un token nuevo a quien ya tiene uno valido. */
    public AuthResponse renovar(String correo) {
        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));
        return respuesta(usuario);
    }

    private AuthResponse respuesta(Usuario usuario) {
        String token = jwtService.generar(usuario.getCorreo(), usuario.getNombre(), usuario.getRol());
        return new AuthResponse(token, usuario.getNombre(), usuario.getCorreo(), usuario.getRol());
    }

    private String limpiarCorreo(String correo) {
        return correo == null ? "" : correo.trim().toLowerCase();
    }

    private boolean correoValido(String correo) {
        String[] partes = correo.split("@");
        return correo.length() <= 100
                && partes.length == 2
                && !partes[0].isEmpty()
                && DOMINIOS_PERMITIDOS.contains(partes[1]);
    }
}
