package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.personas;

import ar.edu.utn.frba.dds.metaMapa.models.entities.personas.Contribuyente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JpaContribuyenteRepository extends JpaRepository<Contribuyente, Long> {
    // Extiende JpaRepository proporcionando métodos básicos: findById, save, findAll, etc.
    Optional<Contribuyente> findByEmail(String email);
}

