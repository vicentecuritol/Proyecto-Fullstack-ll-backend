package cl.restaurasiempre.usuarios.config;

import cl.restaurasiempre.usuarios.model.Usuario;
import cl.restaurasiempre.usuarios.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Al iniciar, asegura los usuarios iniciales de prueba por cada rol. */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepository,
                           PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!usuarioRepository.existsByCorreo("admin@duoc.cl")) {
            usuarioRepository.save(new Usuario("Administrador", "admin@duoc.cl",
                    passwordEncoder.encode("admin1234"), "ADMIN"));
        }
        if (!usuarioRepository.existsByCorreo("vendedor@duoc.cl")) {
            usuarioRepository.save(new Usuario("Vendedor de prueba", "vendedor@duoc.cl",
                    passwordEncoder.encode("vende1234"), "VENDEDOR"));
        }
        if (!usuarioRepository.existsByCorreo("cliente@duoc.cl")) {
            usuarioRepository.save(new Usuario("Cliente de prueba", "cliente@duoc.cl",
                    passwordEncoder.encode("cliente123"), "CLIENTE"));
        }
    }
}
