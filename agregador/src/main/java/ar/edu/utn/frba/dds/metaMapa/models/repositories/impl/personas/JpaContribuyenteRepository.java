package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.personas;

import ar.edu.utn.frba.dds.metaMapa.models.entities.personas.Contribuyente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaContribuyenteRepository extends JpaRepository<Contribuyente, Long> {
    // Extiende JpaRepository proporcionando métodos básicos: findById, save, findAll, etc.
}

