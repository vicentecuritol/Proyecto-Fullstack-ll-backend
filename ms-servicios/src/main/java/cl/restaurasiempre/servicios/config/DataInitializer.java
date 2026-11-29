package cl.restaurasiempre.servicios.config;

import cl.restaurasiempre.servicios.model.Servicio;
import cl.restaurasiempre.servicios.repository.ServicioRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Al iniciar, si la tabla de servicios esta vacia, carga el catalogo inicial. */
@Component
public class DataInitializer implements CommandLineRunner {

    private final ServicioRepository servicioRepository;

    public DataInitializer(ServicioRepository servicioRepository) {
        this.servicioRepository = servicioRepository;
    }

    @Override
    public void run(String... args) {
        if (servicioRepository.count() == 0) {
            servicioRepository.saveAll(List.of(
                new Servicio("Cambio de Pantalla", "Reemplazo de pantalla rota o danada", 35000, "/img/pantalla-rota.jpeg", true),
                new Servicio("Mantenimiento Preventivo", "Limpieza interna y cambio de pasta termica", 20000, "/img/pc-sucio.jpeg", true),
                new Servicio("Cambio de Bateria", "Bateria nueva para smartphones y laptops", 25000, "/img/cambio-bateria.jpg", false),
                new Servicio("Reparacion de Puerto de Carga", "Cambio del conector de carga", 22000, "/img/reparacion-puerto-carga.webp", false),
                new Servicio("Instalacion de Sistema Operativo", "Instalacion y configuracion inicial", 18000, "", false),
                new Servicio("Limpieza de Virus y Optimizacion", "Eliminacion de malware y ajustes de rendimiento", 15000, "", false),
                new Servicio("Cambio de Teclado de Laptop", "Reemplazo de teclado danado", 30000, "", false),
                new Servicio("Reparacion de Consola", "Diagnostico y reparacion de consolas", 40000, "", false),
                new Servicio("Recuperacion de Datos", "Rescate de informacion de discos danados", 45000, "", false),
                new Servicio("Ampliacion de RAM o SSD", "Mejora de memoria y almacenamiento", 28000, "", false)
            ));
        }
    }
}
