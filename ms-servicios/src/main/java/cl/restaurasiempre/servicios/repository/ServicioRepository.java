package cl.restaurasiempre.servicios.repository;

import cl.restaurasiempre.servicios.model.Servicio;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServicioRepository extends JpaRepository<Servicio, Long> {
}
