package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.colecciones;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IColeccionRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
@Profile("jpa")
public interface JpaColeccionRepository extends JpaRepository<Coleccion, Long>{

}
