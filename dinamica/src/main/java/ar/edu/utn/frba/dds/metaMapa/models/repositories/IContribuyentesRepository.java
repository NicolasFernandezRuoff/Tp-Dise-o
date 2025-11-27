package ar.edu.utn.frba.dds.metaMapa.models.repositories;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.contribuyentes.Contribuyente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.Optional;

@Repository
public interface IContribuyentesRepository extends JpaRepository<Contribuyente, Long> {

    Optional<Contribuyente> findById(Long idContribuyente);

    @Query("SELECT CASE WHEN c.rol = 'ADMIN' THEN true ELSE false END FROM Contribuyente c WHERE c.idContribuyente = :idContribuyente")
    Optional<Boolean> esAdministrador(@Param("idContribuyente") Long idContribuyente);

    Contribuyente save(Contribuyente c);

    Optional<Contribuyente> findByemail(String email);

}