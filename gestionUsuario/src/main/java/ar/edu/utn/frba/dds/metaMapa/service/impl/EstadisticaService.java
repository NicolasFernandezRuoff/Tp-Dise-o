package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.CategoriaDTO;
import ar.edu.utn.frba.dds.metaMapa.service.impl.CategoriaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.stream.Collectors;

// Imports para las clases de estadísticas del servicio de estadísticas
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosHoraCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciaCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciasColecciones;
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
                .id(null) // El ID se puede obtener de otra fuente si es necesario
                .build();
    }

    private ColeccionInputDTO crearColeccionInputDTO(Long coleccionId) {
        return ColeccionInputDTO.builder()
                .id(coleccionId)
                .titulo("") // Título vacío ya que solo necesitamos el ID
                .fuentes(List.of()) // Lista vacía de fuentes
                .build();
    }

    public List<EstadisticasHechosCategorias> getPorCategoria(CategoriaDTO categoria) {
        CategoriaInputDTO categoriaInput = convertirACategoriaInputDTO(categoria);
        return webClient.post()
                .uri("/categoria")
                .bodyValue(categoriaInput)
                .retrieve()
                .bodyToFlux(EstadisticasHechosCategorias.class)
                .collectList()
                .block();
    }

    public List<EstadisticasHechosHoraCategorias> getPorHoraYCategoria(CategoriaDTO categoria) {
        CategoriaInputDTO categoriaInput = convertirACategoriaInputDTO(categoria);
        return webClient.post()
                .uri("/hora-categoria")
                .bodyValue(categoriaInput)
                .retrieve()
                .bodyToFlux(EstadisticasHechosHoraCategorias.class)
                .collectList()
                .block();
    }

    public List<EstadisticasHechosProvinciaCategorias> getPorProvinciaYCategoria(List<CategoriaDTO> categorias) {
        List<CategoriaInputDTO> categoriasInput = categorias.stream()
                .map(this::convertirACategoriaInputDTO)
                .collect(Collectors.toList());
        return webClient.post()
                .uri("/prov-categoria")
                .bodyValue(categoriasInput)
                .retrieve()
                .bodyToFlux(EstadisticasHechosProvinciaCategorias.class)
                .collectList()
                .block();
    }

    public List<EstadisticasHechosProvinciasColecciones> getPorProvinciaYColeccion(Long coleccionId) {
        ColeccionInputDTO coleccionInput = crearColeccionInputDTO(coleccionId);
        return webClient.post()
                .uri("/prov-colec")
                .bodyValue(coleccionInput)
                .retrieve()
                .bodyToFlux(EstadisticasHechosProvinciasColecciones.class)
                .collectList()
                .block();
    }

    public List<CategoriaDTO> obtenerCategorias() {
        return categoriaService.obtenerCategorias().collectList().block();
    }

    public List<EstadisticasHechosCategorias> getEstadisticasHechosCategoriasToFront() {
        return this.obtenerCategorias()
            .stream()
            .flatMap(categoria -> this.getPorCategoria(categoria).stream()).collect(Collectors.toList());
    }

    public List<EstadisticasHechosHoraCategorias> getEstadisticasHoraCategoriasToFront() {
        return this.obtenerCategorias()
            .stream()
            .flatMap(categoria -> this.getPorHoraYCategoria(categoria).stream()).collect(Collectors.toList());
    }

    public List<EstadisticasHechosProvinciaCategorias> getEstadisticasProvinciaCategoriasToFront() {
        return this.getPorProvinciaYCategoria(this.obtenerCategorias());
    }

    public List<EstadisticasHechosProvinciasColecciones> getEstadisticasProvinciaColeccionesToFront(Long coleccionId) {
        return this.getPorProvinciaYColeccion(coleccionId);
    }

}
