package ar.edu.utn.frba.dds.metaMapa.services;

import ar.edu.utn.frba.dds.metaMapa.dtos.input.CategoriaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.dtos.input.ColeccionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.dtos.output.*;
import ar.edu.utn.frba.dds.metaMapa.models.dto.CategoriaDTO;
import ar.edu.utn.frba.dds.metaMapa.service.impl.CategoriaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EstadisticaService {

    private final WebClient webClient;
    private final CategoriaService categoriaService;

    public EstadisticaService(@Value("${APIEstadistica.api.base-url}") String baseUrl, CategoriaService categoriaService) {
        this.webClient = WebClient.builder().baseUrl(baseUrl).build();
        this.categoriaService = categoriaService;
    }

    public List<EstadisticasHechosCategorias> getPorCategoria(CategoriaDTO categoria) {
        return webClient.get()
                .uri("/categoria")
                .bodyValue(categoria)
                .retrieve()
                .bodyToFlux(EstadisticasHechosCategorias.class)
                .collectList()
                .block();
    }

//    public List<EstadisticasHechosHoraCategorias> getPorHoraYCategoria(CategoriaInputDTO categoria) {
//        return webClient.get()
//                .uri("/hora-categoria")
//                .bodyValue(categoria)
//                .retrieve()
//                .bodyToFlux(EstadisticasHechosHoraCategorias.class)
//                .collectList()
//                .block();
//    }
//
//    public List<EstadisticasHechosProvinciaCategorias> getPorProvinciaYCategoria(List<CategoriaInputDTO> categorias) {
//        return webClient.get()
//                .uri("/prov-categoria")
//                .bodyValue(categorias)
//                .retrieve()
//                .bodyToFlux(EstadisticasHechosProvinciaCategorias.class)
//                .collectList()
//                .block();
//    }
//
//    public List<EstadisticasHechosProvinciasColecciones> getPorProvinciaYColeccion(ColeccionInputDTO coleccion) {
//        return webClient.get()
//                .uri("/prov-colec")
//                .bodyValue(coleccion)
//                .retrieve()
//                .bodyToFlux(EstadisticasHechosProvinciasColecciones.class)
//                .collectList()
//                .block();
//    }
//

    public List<CategoriaDTO> obtenerCategorias() {
        return categoriaService.obtenerCategorias().collectList().block();
    }

    public List<EstadisticasHechosCategorias> getEstadisticasHechosCategoriasToFront() {
        return this.obtenerCategorias()
            .stream()
            .flatMap(categoria -> this.getPorCategoria(categoria).stream()).collect(Collectors.toList());
    }

}
