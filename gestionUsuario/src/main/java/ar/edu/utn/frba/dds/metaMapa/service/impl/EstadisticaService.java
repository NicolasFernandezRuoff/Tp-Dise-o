package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.CategoriaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.estadisticas.EstadisticaHechosCategoriaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.estadisticas.EstadisticaHechosHoraCategoriaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.estadisticas.EstadisticaHechosProvinciaCategoriaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.estadisticas.EstadisticaHechosProvinciaColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.service.impl.CategoriaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.stream.Collectors;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.CategoriaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.ColeccionInputDTO;

@Service("estadisticaClientService")
public class EstadisticaService {

    private final WebClient webClient;
    private final CategoriaService categoriaService;

    public EstadisticaService(@Value("${APIEstadistica.api.base-url}") String baseUrl, CategoriaService categoriaService) {
        this.webClient = WebClient.builder().baseUrl(baseUrl).build();
        this.categoriaService = categoriaService;
    }

    private CategoriaInputDTO convertirACategoriaInputDTO(CategoriaDTO categoriaDTO) {
        return CategoriaInputDTO.builder()
                .nombre(categoriaDTO.getCategoria())
                .id(categoriaDTO.getId()) // Usar el ID de la categoría
                .build();
    }

    private ColeccionInputDTO crearColeccionInputDTO(Long coleccionId) {
        return ColeccionInputDTO.builder()
                .id(coleccionId)
                .titulo("") // Título vacío ya que solo necesitamos el ID
                .fuentes(List.of()) // Lista vacía de fuentes
                .build();
    }

    public List<EstadisticaHechosCategoriaDTO> getPorCategoria(CategoriaDTO categoria) {
        System.out.println("[EstadisticaService] Llamando endpoint /categoria para categoría: " + categoria.getCategoria() + " (ID: " + categoria.getId() + ")");
        CategoriaInputDTO categoriaInput = convertirACategoriaInputDTO(categoria);
        System.out.println("[EstadisticaService] CategoriaInputDTO creado: " + categoriaInput);
        
        try {
            var resultado = webClient.post()
                    .uri("/categoria")
                    .bodyValue(categoriaInput)
                    .retrieve()
                    .bodyToFlux(EstadisticaHechosCategoriaDTO.class)
                    .collectList()
                    .block();
            System.out.println("[EstadisticaService] Respuesta del endpoint /categoria: " + (resultado != null ? resultado.size() : 0) + " elementos");
            return resultado;
        } catch (Exception e) {
            System.err.println("[EstadisticaService] Error en endpoint /categoria: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    public List<EstadisticaHechosHoraCategoriaDTO> getPorHoraYCategoria(CategoriaDTO categoria) {
        System.out.println("[EstadisticaService] Llamando endpoint /hora-categoria para categoría: " + categoria.getCategoria() + " (ID: " + categoria.getId() + ")");
        CategoriaInputDTO categoriaInput = convertirACategoriaInputDTO(categoria);
        System.out.println("[EstadisticaService] CategoriaInputDTO creado para hora: " + categoriaInput);
        
        try {
            var resultado = webClient.post()
                    .uri("/hora-categoria")
                    .bodyValue(categoriaInput)
                    .retrieve()
                    .bodyToFlux(EstadisticaHechosHoraCategoriaDTO.class)
                    .collectList()
                    .block();
            System.out.println("[EstadisticaService] Respuesta del endpoint /hora-categoria: " + (resultado != null ? resultado.size() : 0) + " elementos");
            return resultado;
        } catch (Exception e) {
            System.err.println("[EstadisticaService] Error en endpoint /hora-categoria: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    public List<EstadisticaHechosProvinciaCategoriaDTO> getPorProvinciaYCategoria(List<CategoriaDTO> categorias) {
        List<CategoriaInputDTO> categoriasInput = categorias.stream()
                .map(this::convertirACategoriaInputDTO)
                .collect(Collectors.toList());
        return webClient.post()
                .uri("/prov-categoria")
                .bodyValue(categoriasInput)
                .retrieve()
                .bodyToFlux(EstadisticaHechosProvinciaCategoriaDTO.class)
                .collectList()
                .block();
    }

    public List<EstadisticaHechosProvinciaColeccionDTO> getPorProvinciaYColeccion(Long coleccionId) {
        ColeccionInputDTO coleccionInput = crearColeccionInputDTO(coleccionId);
        return webClient.post()
                .uri("/prov-colec")
                .bodyValue(coleccionInput)
                .retrieve()
                .bodyToFlux(EstadisticaHechosProvinciaColeccionDTO.class)
                .collectList()
                .block();
    }

    public List<ar.edu.utn.frba.dds.metaMapa.models.dto.estadisticas.EstadisticasSolicitudesSpamDTO> getEstadisticasSpam() {
        System.out.println("[EstadisticaService] Llamando endpoint /spam...");
        try {
            var resultado = webClient.get()
                    .uri("/spam")
                    .retrieve()
                    .bodyToFlux(ar.edu.utn.frba.dds.metaMapa.models.dto.estadisticas.EstadisticasSolicitudesSpamDTO.class)
                    .collectList()
                    .block();
            System.out.println("[EstadisticaService] Respuesta del endpoint /spam: " + (resultado != null ? resultado.size() : 0) + " elementos");
            return resultado;
        } catch (Exception e) {
            System.err.println("[EstadisticaService] Error en endpoint /spam: " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }

    public List<CategoriaDTO> obtenerCategorias() {
        return categoriaService.obtenerCategorias().collectList().block();
    }

    public List<EstadisticaHechosCategoriaDTO> getEstadisticasHechosCategoriasToFront() {
        System.out.println("[EstadisticaService] Obteniendo categorías...");
        var categorias = this.obtenerCategorias();
        System.out.println("[EstadisticaService] Categorías obtenidas: " + categorias.size());
        
        return categorias.stream()
            .flatMap(categoria -> {
                System.out.println("[EstadisticaService] Procesando categoría: " + categoria.getCategoria() + " (ID: " + categoria.getId() + ")");
                try {
                    var resultado = this.getPorCategoria(categoria);
                    System.out.println("[EstadisticaService] Resultado para categoría " + categoria.getCategoria() + ": " + resultado.size() + " estadísticas");
                    // Filtrar solo las categorías que tienen hechos (cantidadHechos > 0)
                    return resultado.stream().filter(estadistica -> estadistica.getCantidadHechos() > 0);
                } catch (Exception e) {
                    System.err.println("[EstadisticaService] Error procesando categoría " + categoria.getCategoria() + ": " + e.getMessage());
                    e.printStackTrace();
                    return java.util.stream.Stream.empty();
                }
            }).collect(Collectors.toList());
    }

    public List<EstadisticaHechosHoraCategoriaDTO> getEstadisticasHoraCategoriasToFront() {
        System.out.println("[EstadisticaService] Obteniendo estadísticas por hora y categoría...");
        var categorias = this.obtenerCategorias();
        System.out.println("[EstadisticaService] Categorías obtenidas para hora: " + categorias.size());
        
        return categorias.stream()
            .flatMap(categoria -> {
                System.out.println("[EstadisticaService] Procesando categoría para hora: " + categoria.getCategoria() + " (ID: " + categoria.getId() + ")");
                try {
                    var resultado = this.getPorHoraYCategoria(categoria);
                    System.out.println("[EstadisticaService] Resultado hora para categoría " + categoria.getCategoria() + ": " + resultado.size() + " estadísticas");
                    // Filtrar solo las categorías que tienen hechos (cantidadHechos > 0)
                    return resultado.stream().filter(estadistica -> estadistica.getCantidadHechos() > 0);
                } catch (Exception e) {
                    System.err.println("[EstadisticaService] Error procesando hora para categoría " + categoria.getCategoria() + ": " + e.getMessage());
                    e.printStackTrace();
                    return java.util.stream.Stream.empty();
                }
            }).collect(Collectors.toList());
    }

    public List<EstadisticaHechosProvinciaCategoriaDTO> getEstadisticasProvinciaCategoriasToFront() {
        var resultado = this.getPorProvinciaYCategoria(this.obtenerCategorias());
        // Filtrar solo las categorías que tienen hechos (cantidadHechos > 0)
        return resultado.stream()
                .filter(estadistica -> estadistica.getCantidadHechos() > 0)
                .collect(Collectors.toList());
    }

    public List<EstadisticaHechosProvinciaColeccionDTO> getEstadisticasProvinciaColeccionesToFront(Long coleccionId) {
        return this.getPorProvinciaYColeccion(coleccionId);
    }

}
