package cl.restaurasiempre.usuarios.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.restaurasiempre.usuarios.dto.AuthDtos.AuthResponse;
import cl.restaurasiempre.usuarios.dto.AuthDtos.LoginRequest;
import cl.restaurasiempre.usuarios.dto.AuthDtos.RegistroRequest;
import cl.restaurasiempre.usuarios.model.Usuario;
import cl.restaurasiempre.usuarios.repository.UsuarioRepository;
import cl.restaurasiempre.usuarios.security.JwtService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void registrar_exitoso_asignaRolClienteYRetornaToken() {
        RegistroRequest req = new RegistroRequest("Ana Perez", "ANA@DUOC.CL", "1234");
        when(usuarioRepository.existsByCorreo("ana@duoc.cl")).thenReturn(false);
        when(passwordEncoder.encode("1234")).thenReturn("hash-bcrypt");
        when(jwtService.generar("ana@duoc.cl", "Ana Perez", "CLIENTE")).thenReturn("jwt-token");

        AuthResponse res = authService.registrar(req);

        assertEquals("jwt-token", res.token());
        assertEquals("CLIENTE", res.rol());
        assertEquals("ana@duoc.cl", res.correo());
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    void registrar_correoDuplicado_lanza409() {
        RegistroRequest req = new RegistroRequest("Ana Perez", "ana@duoc.cl", "1234");
        when(usuarioRepository.existsByCorreo("ana@duoc.cl")).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> authService.registrar(req));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void registrar_datosInvalidos_lanza400() {
        RegistroRequest req = new RegistroRequest("Ana", "ana@hotmail.com", "1234");

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> authService.registrar(req));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void login_exitoso_retornaTokenYRol() {
        Usuario usuario = new Usuario("Vendedor", "vendedor@duoc.cl", "hash", "VENDEDOR");
        when(usuarioRepository.findByCorreo("vendedor@duoc.cl")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("vende1234", "hash")).thenReturn(true);
        when(jwtService.generar("vendedor@duoc.cl", "Vendedor", "VENDEDOR")).thenReturn("jwt-vendedor");

        AuthResponse res = authService.login(new LoginRequest("vendedor@duoc.cl", "vende1234"));

        assertEquals("jwt-vendedor", res.token());
        assertEquals("VENDEDOR", res.rol());
    }

    @Test
    void login_passwordIncorrecta_lanza401() {
        Usuario usuario = new Usuario("Cliente", "cliente@duoc.cl", "hash", "CLIENTE");
        when(usuarioRepository.findByCorreo("cliente@duoc.cl")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("mala", "hash")).thenReturn(false);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.login(new LoginRequest("cliente@duoc.cl", "mala")));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }
}
