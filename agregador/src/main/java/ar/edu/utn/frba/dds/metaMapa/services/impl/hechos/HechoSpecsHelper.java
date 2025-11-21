package ar.edu.utn.frba.dds.metaMapa.services.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import org.springframework.data.jpa.domain.Specification;
import ar.edu.utn.frba.dds.metaMapa.models.entities.personas.Contribuyente;
import java.time.LocalDateTime;
import java.util.List;

public class HechoSpecsHelper {

    public static Specification<Hecho> isNotEliminado(){
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("eliminado"), false);
    }

    public static Specification<Hecho> ocurredBetween(LocalDateTime fechaInicial, LocalDateTime fechaFinal) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.between(root.get("fechaAcontecimiento"), fechaInicial, fechaFinal);
    }

    public static Specification<Hecho> hasCategoria(String categoria) {
        return ((root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("categoria").get("descripcion"), categoria));
    }

    public static Specification<Hecho> containsTitulo(String titulo) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.like(root.get("titulo"), "%" + titulo + "%");
    }

    public static Specification<Hecho> isFromProvincia(String provincia) {
        return (root, query, criteriaBuilder) -> criteriaBuilder
                .equal(root.get("ubicacion")
                        .get("localidad")
                        .get("municipio")
                        .get("provincia").get("nombre"), provincia);
    };

    public static Specification<Hecho> isFromLocalidad(String localidad) {
        return (root, query, criteriaBuilder) -> criteriaBuilder
                .equal(root.get("ubicacion")
                        .get("localidad").get("nombre"), localidad);
    }

    public static Specification<Hecho> isFromMunicipio(String municipio) {
        return (root, query, criteriaBuilder) -> criteriaBuilder
                .equal(root.get("ubicacion")
                        .get("localidad")
                        .get("municipio").get("nombre"), municipio);
    }

    public static Specification<Hecho> hasIdIn(List<Long> ids) {
        return (root, query, criteriaBuilder) -> root.get("id").in(ids);
    }

    public static Specification<Hecho> hasContribuyente(Contribuyente contribuyente) {
        return (root, query, criteriaBuilder) -> {
            if (contribuyente == null) {
                return criteriaBuilder.isNull(root.get("contribuyente"));
            }
            return criteriaBuilder.equal(root.get("contribuyente"), contribuyente);
        };
    }

    public static Specification<Hecho> hasContribuyenteId(Long idContribuyente) {
        return (root, query, criteriaBuilder) -> {
            if (idContribuyente == null) {
                return criteriaBuilder.isNull(root.get("contribuyente"));
            }
            return criteriaBuilder.equal(root.get("contribuyente").get("contr_id"), idContribuyente);
        };
    }
}
