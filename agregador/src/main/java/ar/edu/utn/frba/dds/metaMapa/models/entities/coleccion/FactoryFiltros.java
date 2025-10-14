package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.services.impl.hechos.HechoSpecsHelper;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public class FactoryFiltros {

    public static Specification<Hecho> crearFiltro(FiltrosDTO filtros) {


        Specification<Hecho> filtroBase = Specification.where(HechoSpecsHelper.isNotEliminado());

        if (!filtros.getProvincias().isEmpty()) {
            Specification<Hecho> specProv = filtros.getProvincias()
                    .stream()
                    .map(HechoSpecsHelper::isFromProvincia)
                    .reduce(Specification::or)
                    .orElse(null);

            if (specProv != null) {
                filtroBase = filtroBase.and(specProv);
            }
        }

        if (!filtros.getLocalidades().isEmpty()) {
            Specification<Hecho> specLoc = filtros.getLocalidades()
                    .stream()
                    .map(HechoSpecsHelper::isFromLocalidad)
                    .reduce(Specification::or)
                    .orElse(null);

            if (specLoc != null) {
                filtroBase = filtroBase.and(specLoc);
            }
        }

        if (!filtros.getMunicipios().isEmpty()) {
            Specification<Hecho> specMun = filtros.getMunicipios()
                    .stream()
                    .map(HechoSpecsHelper::isFromMunicipio)
                    .reduce(Specification::or)
                    .orElse(null);

            if (specMun != null) {
                filtroBase = filtroBase.and(specMun);
            }
        }

        if (!filtros.getCategorias().isEmpty()) {
            Specification<Hecho> specCate = filtros.getCategorias()
                    .stream()
                    .map(HechoSpecsHelper::hasCategoria)
                    .reduce(Specification::or)
                    .orElse(null);

            if (specCate != null) {
                filtroBase = filtroBase.and(specCate);
            }
        }

        if (!filtros.getTitulos().isEmpty()) {
            Specification<Hecho> specTitle = filtros.getTitulos()
                    .stream()
                    .map(HechoSpecsHelper::containsTitulo)
                    .reduce(Specification::or)
                    .orElse(null);

            if (specTitle != null) {
                filtroBase = filtroBase.and(specTitle);
            }
        }

        Optional<String> fechaInicioOpt = filtros.getFechaInicio();
        Optional<String> fechaFinOpt = filtros.getFechaFin();

        if (fechaInicioOpt.isPresent() && fechaFinOpt.isPresent()) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            LocalDateTime inicio = LocalDateTime.parse(fechaInicioOpt.get(), formatter);
            LocalDateTime fin = LocalDateTime.parse(fechaFinOpt.get(), formatter);
            Specification<Hecho> specFecha = HechoSpecsHelper.ocurredBetween(inicio, fin);
            filtroBase = filtroBase.and(specFecha);
        }

        return filtroBase;
    }
}