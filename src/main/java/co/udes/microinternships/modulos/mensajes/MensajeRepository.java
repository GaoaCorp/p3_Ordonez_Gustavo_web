package co.udes.microinternships.modulos.mensajes;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MensajeRepository extends JpaRepository<Mensaje, UUID> {

    List<Mensaje> findByReceptorEmailOrderByFechaEnvioDesc(String receptorEmail);

    List<Mensaje> findByEmisorEmailOrderByFechaEnvioDesc(String emisorEmail);

    long countByReceptorEmailAndLeidoFalse(String receptorEmail);
}