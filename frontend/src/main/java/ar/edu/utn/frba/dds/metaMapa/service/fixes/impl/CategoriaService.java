package ar.edu.utn.frba.dds.metaMapa.service.fixes.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.CategoriaDTO;
import ar.edu.utn.frba.dds.metaMapa.service.WebApiCallerService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ICategoriaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

@Service
public class CategoriaService implements ICategoriaService {
    private final WebApiCallerService webApiCallerService;
    private final String agregadorUrl;
    private final String categoriasUrl;

    public CategoriaService(@Value("${agregador.service.url}") String agregadorUrl,
                            @Value("${categorias.url}") String categoriasUrl,
                            WebApiCallerService webApiCallerService) {
        this.webApiCallerService = webApiCallerService;
        this.agregadorUrl = agregadorUrl;
        this.categoriasUrl = categoriasUrl;
    }

    @Override
    public List<CategoriaDTO> getAllCategorias() {
        System.out.println("Iniciando lista de categorias");
        String finalUrl = agregadorUrl + categoriasUrl;
        List<CategoriaDTO> response = webApiCallerService.getListMono(finalUrl, CategoriaDTO.class);

        List<CategoriaDTO> categorias = response.stream()
                .map(r -> new CategoriaDTO(r.getCategoria()))
                .toList();

        System.out.println("Lista de categorias: " + categorias);
        return categorias;
    }
}