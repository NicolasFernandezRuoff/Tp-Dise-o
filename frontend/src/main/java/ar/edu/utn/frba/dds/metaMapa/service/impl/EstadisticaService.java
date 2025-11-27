package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.*;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.estadisticas.EstadisticaHechosCategoriaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.estadisticas.EstadisticaHechosHoraCategoriaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.estadisticas.EstadisticaHechosProvinciaCategoriaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.estadisticas.EstadisticaHechosProvinciaColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.estadisticas.EstadisticasSolicitudesSpamDTO;
import ar.edu.utn.frba.dds.metaMapa.service.WebApiCallerService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IEstadisticaService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.ICategoriaService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IColeccionService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service("estadisticaServiceFrontend")
public class EstadisticaService implements IEstadisticaService {

    private final WebApiCallerService webApiCallerService;
    private final ICategoriaService categoriaService;
    private final IColeccionService coleccionService;
    private final String baseUrl;

    public EstadisticaService(@Value("${APIEstadistica.api.base-url}") String baseUrl,
                              ICategoriaService categoriaService,
                              IColeccionService coleccionService,
                              WebApiCallerService webApiCallerService) {
        this.baseUrl = baseUrl;
        this.categoriaService = categoriaService;
        this.coleccionService = coleccionService;
        this.webApiCallerService = webApiCallerService;
    }

    private CategoriaInputDTO crearCategoriaInputDTO(Long categoriaId) {
        return CategoriaInputDTO.builder()
                .id(categoriaId)
                .build();
    }

    private ColeccionInputDTO crearColeccionInputDTO(Long coleccionId) {
        return ColeccionInputDTO.builder()
                .id(coleccionId)
                .fuentes(List.of())
                .titulo("")
                .build();
    }

    @Override
    public List<EstadisticaHechosCategoriaDTO> getEstadisticasHechosCategoriasToFront(Long categoriaId) {
        try {
            System.out.println("[EstadisticaService] Llamando endpoint /categoria (Optimizado)");

            CategoriaInputDTO payload = crearCategoriaInputDTO(categoriaId);

            var resultados = webApiCallerService.postListPublic(
                    baseUrl + "/categoria",
                    payload,
                    EstadisticaHechosCategoriaDTO.class
            );

            return resultados.stream().collect(Collectors.toList());

        } catch (Exception e) {
            System.err.println("[EstadisticaService] Error en endpoint /categoria: " + e.getMessage());
            return List.of();
        }
    }

    @Override
    public List<EstadisticaHechosHoraCategoriaDTO> getEstadisticasHoraCategoriasToFront(Long categoriaId) {
        try {
            System.out.println("[EstadisticaService] Llamando endpoint /hora-categoria (Optimizado)");

            // El backend maneja si el ID es null (Top 10) o tiene valor (Filtro).
            CategoriaInputDTO payload = crearCategoriaInputDTO(categoriaId);

            var resultados = webApiCallerService.postListPublic(
                    baseUrl + "/hora-categoria",
                    payload,
                    EstadisticaHechosHoraCategoriaDTO.class
            );

            return resultados.stream().collect(Collectors.toList());

        } catch (Exception e) {
            System.err.println("[EstadisticaService] Error en endpoint /hora-categoria: " + e.getMessage());
            return List.of();
        }
    }

    @Override
    public List<EstadisticaHechosProvinciaCategoriaDTO> getEstadisticasProvinciaCategoriasToFront(Long categoriaId) {

        List<CategoriaInputDTO> categoriasInput;
        if (categoriaId != null) {
            // Enviar solo la categoría específica
            CategoriaInputDTO filtro = crearCategoriaInputDTO(categoriaId);
            categoriasInput = List.of(filtro);
        } else {
            // Enviar lista vacía para indicar "Traer Top 10"
            categoriasInput = List.of();
        }

        try {
            var resultado = webApiCallerService.postListPublic(
                    baseUrl + "/prov-categoria",
                    categoriasInput,
                    EstadisticaHechosProvinciaCategoriaDTO.class
            );

            return resultado.stream()
                    .filter(estadistica -> estadistica.getCantidadHechos() > 0)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            System.err.println("[EstadisticaService] Error en endpoint /prov-categoria: " + e.getMessage());
            return List.of();
        }
    }

    @Override
    public List<EstadisticaHechosProvinciaColeccionDTO> getEstadisticasProvinciaColeccionesToFront(Long coleccionId) {
        ColeccionInputDTO coleccionInput = crearColeccionInputDTO(coleccionId);
        return webApiCallerService.postListPublic(baseUrl + "/prov-colec", coleccionInput, EstadisticaHechosProvinciaColeccionDTO.class);
    }

    @Override
    public List<EstadisticasSolicitudesSpamDTO> getEstadisticasSpam() {
        System.out.println("[EstadisticaService] Llamando endpoint /spam...");
        try {
            return webApiCallerService.getListPublic(baseUrl + "/spam", EstadisticasSolicitudesSpamDTO.class);
        } catch (Exception e) {
            System.err.println("[EstadisticaService] Error en endpoint /spam: " + e.getMessage());
            return List.of();
        }
    }
}

