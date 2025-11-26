package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.CategoriaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.CategoriaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionInputDTO;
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

import java.util.ArrayList;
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

    private CategoriaInputDTO convertirACategoriaInputDTO(CategoriaDTO categoriaDTO) {
        return CategoriaInputDTO.builder()
                .nombre(categoriaDTO.getCategoria())
                .id(categoriaDTO.getId())
                .build();
    }

    private ColeccionInputDTO crearColeccionInputDTO(Long coleccionId) {
        return ColeccionInputDTO.builder()
                .id(coleccionId)
                .fuentes(List.of())
                .titulo("")
                .build();
    }

    private List<EstadisticaHechosCategoriaDTO> getPorCategoria(CategoriaDTO categoria) {
        System.out.println("[EstadisticaService] Llamando endpoint /categoria para categoría: " + categoria.getCategoria());
        CategoriaInputDTO categoriaInput = convertirACategoriaInputDTO(categoria);

        try {
            return webApiCallerService.postListPublic(baseUrl + "/categoria", categoriaInput, EstadisticaHechosCategoriaDTO.class);
        } catch (Exception e) {
            System.err.println("[EstadisticaService] Error en endpoint /categoria: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private List<EstadisticaHechosHoraCategoriaDTO> getPorHoraYCategoria(CategoriaDTO categoria) {
        System.out.println("[EstadisticaService] Llamando endpoint /hora-categoria para categoría: " + categoria.getCategoria());
        CategoriaInputDTO categoriaInput = convertirACategoriaInputDTO(categoria);

        try {
            return webApiCallerService.postListPublic(baseUrl + "/hora-categoria", categoriaInput, EstadisticaHechosHoraCategoriaDTO.class);
        } catch (Exception e) {
            System.err.println("[EstadisticaService] Error en endpoint /hora-categoria: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private List<EstadisticaHechosProvinciaCategoriaDTO> getPorProvinciaYCategoria(List<CategoriaDTO> categorias) {
        List<CategoriaInputDTO> categoriasInput = categorias.stream()
                .map(this::convertirACategoriaInputDTO)
                .collect(Collectors.toList());
        
        return webApiCallerService.postListPublic(baseUrl + "/prov-categoria", categoriasInput, EstadisticaHechosProvinciaCategoriaDTO.class);
    }

    private List<EstadisticaHechosProvinciaColeccionDTO> getPorProvinciaYColeccion(Long coleccionId) {
        ColeccionInputDTO coleccionInput = crearColeccionInputDTO(coleccionId);
        return webApiCallerService.postListPublic(baseUrl + "/prov-colec", coleccionInput, EstadisticaHechosProvinciaColeccionDTO.class);
    }

    @Override
    public List<EstadisticasSolicitudesSpamDTO> getEstadisticasSpam() {
        System.out.println("[EstadisticaService] Llamando endpoint /spam...");
        try {
            return webApiCallerService.getList(baseUrl + "/spam", EstadisticasSolicitudesSpamDTO.class);
        } catch (Exception e) {
            System.err.println("[EstadisticaService] Error en endpoint /spam: " + e.getMessage());
            return List.of();
        }
    }

    @Override
    public List<CategoriaDTO> obtenerCategorias() {
        return categoriaService.getAllCategorias();
    }

    @Override
    public List<ColeccionDTO> obtenerColecciones() {
        return coleccionService.buscarTodas(null);
    }

    @Override
    public List<EstadisticaHechosCategoriaDTO> getEstadisticasHechosCategoriasToFront(Long categoriaId) {
        System.out.println("[EstadisticaService] Obteniendo categorías...");
        var categorias = this.obtenerCategorias();

        if (categoriaId != null) {
            System.out.println("[EstadisticaService] Filtrando por categoría ID: " + categoriaId);
            categorias = categorias.stream()
                    .filter(categoria -> categoria.getId().equals(categoriaId))
                    .toList();
        }

        var resultados = categorias.stream()
                .flatMap(categoria -> {
                    try {
                        var resultado = this.getPorCategoria(categoria);
                        return resultado.stream().filter(estadistica -> estadistica.getCantidadHechos() > 0);
                    } catch (Exception e) {
                        System.err.println("[EstadisticaService] Error procesando categoría " + categoria.getCategoria() + ": " + e.getMessage());
                        return java.util.stream.Stream.empty();
                    }
                }).collect(Collectors.toList());

        if (categoriaId == null) {
            return resultados.stream()
                    .sorted((a, b) -> Long.compare(b.getCantidadHechos(), a.getCantidadHechos()))
                    .limit(10)
                    .collect(Collectors.toList());
        }

        return resultados;
    }

    @Override
    public List<EstadisticaHechosHoraCategoriaDTO> getEstadisticasHoraCategoriasToFront(Long categoriaId) {
        System.out.println("[EstadisticaService] Obteniendo estadísticas por hora y categoría...");
        var categorias = this.obtenerCategorias();

        if (categoriaId != null) {
            categorias = categorias.stream()
                    .filter(categoria -> categoria.getId().equals(categoriaId))
                    .toList();
        }

        return categorias.stream()
                .flatMap(categoria -> {
                    try {
                        var resultado = this.getPorHoraYCategoria(categoria);
                        return resultado.stream().filter(estadistica -> estadistica.getCantidadHechos() > 0);
                    } catch (Exception e) {
                        System.err.println("[EstadisticaService] Error procesando hora para categoría " + categoria.getCategoria() + ": " + e.getMessage());
                        return java.util.stream.Stream.empty();
                    }
                }).collect(Collectors.toList());
    }

    @Override
    public List<EstadisticaHechosProvinciaCategoriaDTO> getEstadisticasProvinciaCategoriasToFront(Long categoriaId) {
        var categorias = this.obtenerCategorias();

        if (categoriaId != null) {
            categorias = categorias.stream()
                    .filter(categoria -> categoria.getId().equals(categoriaId))
                    .collect(Collectors.toList());
        }

        var resultado = this.getPorProvinciaYCategoria(categorias);
        var resultadosFiltrados = resultado.stream()
                .filter(estadistica -> estadistica.getCantidadHechos() > 0)
                .collect(Collectors.toList());

        if (categoriaId == null) {
            return resultadosFiltrados.stream()
                    .sorted((a, b) -> Long.compare(b.getCantidadHechos(), a.getCantidadHechos()))
                    .limit(10)
                    .collect(Collectors.toList());
        }

        return resultadosFiltrados;
    }

    @Override
    public List<EstadisticaHechosProvinciaColeccionDTO> getEstadisticasProvinciaColeccionesToFront(Long coleccionId) {
        // Si no hay filtro de colección, enviar null para obtener todas las estadísticas
        Long idParaEnviar = coleccionId;
        if (coleccionId == null) {
            System.out.println("[EstadisticaService] Sin filtro de colección, obteniendo todas las estadísticas");
        } else {
            System.out.println("[EstadisticaService] Filtrando por colección ID: " + coleccionId);
        }
        return this.getPorProvinciaYColeccion(idParaEnviar);
    }
}

