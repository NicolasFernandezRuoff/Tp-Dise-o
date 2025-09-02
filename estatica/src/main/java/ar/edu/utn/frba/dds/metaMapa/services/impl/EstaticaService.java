package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.models.MapperEstatica.MapperEstatica;
import ar.edu.utn.frba.dds.metaMapa.models.MapperEstatica.dto.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.lector.FuenteEstatica;
import ar.edu.utn.frba.dds.metaMapa.models.entities.lector.LectorCsvStrategy;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ArchivoInvalidoException;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ErrorDeAcceso;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.RecursoNoEnocontrado;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.validaciones;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechosRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IPathRepository;
import ar.edu.utn.frba.dds.metaMapa.services.IEstaticaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class EstaticaService implements IEstaticaService {
    private IPathRepository pathRepository;
    private IHechosRepository hechosRepository;
    private WebClient webClient;
    private String pushBase = "/api/agregacion/fuentes";

    public EstaticaService(
            IPathRepository pathRepository,
            IHechosRepository hechosRepository,
            @Value("${APIAgregacion.api.base-url}") String baseUrl) {
        this.pathRepository = pathRepository;
        this.hechosRepository = hechosRepository;
        this.webClient = WebClient.builder().baseUrl(baseUrl + pushBase).build();
    }

    @Override
    public List<HechoDTO> obternerTodosLosHechosDeEstatica(LocalDateTime updateAt) {
        List<Hecho> hechos = new ArrayList<>();
        List<Long> IdsFuentes = this.pathRepository.todosLosPaths();
        for (Long idFuente : IdsFuentes) {
            if (!this.hechosRepository.perteneceLaFuente(idFuente)) {
                String path = this.pathRepository.idPorPath(idFuente);
                hechos.addAll(this.obtenerHechosPorPath(path, idFuente));
            } else {
                hechos.addAll(this.hechosRepository.hechosPorIdFuente(idFuente, updateAt));
            }
        }
        return hechos.stream().map(MapperEstatica::hechoToHechoDTO).toList();
    }

    private List<Hecho> obtenerHechosPorPath(String path, Long idFuente) {
        try {
            FuenteEstatica fuente = new FuenteEstatica(path, idFuente);
            LectorCsvStrategy lectorArchivo = new LectorCsvStrategy();
            fuente.setLector(lectorArchivo);
            List<Hecho> hechos = fuente.obtenerHechos();
            this.hechosRepository.guardarHechsoPorIdFuente(idFuente, hechos);
            return hechos;
        } catch (ArchivoInvalidoException e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public List<HechoDTO> obtenerHechosPorFuente(Long id, LocalDateTime updateAt) {
        if (this.hechosRepository.perteneceLaFuente(id)) {
            List<Hecho> hechos = this.hechosRepository.hechosPorIdFuente(id, updateAt);
            return hechos.stream().map(MapperEstatica::hechoToHechoDTO).toList(); // Retorno si lo tengo en el diccionario
        }
        if (this.pathRepository.tienePathLaFuente(id)) {
            String path = this.pathRepository.idPorPath(id);
            List<Hecho> hechos = this.obtenerHechosPorPath(path, id);
            return hechos.stream().map(MapperEstatica::hechoToHechoDTO).toList();
        } else {
            throw new RecursoNoEnocontrado("Fuente no encontrada al idPorPath: ");
        }

    }

    @Override
    public Mono<String> agregarPath(String path) {
        try {
            validaciones.esArchivoCsv(path);

            return this.crearFuenteEstatica(path)
                    .map(id -> "IdFuente: " + id + "\n");

        } catch (ArchivoInvalidoException e) {
            return Mono.error(new ErrorDeAcceso("El archivo tiene un formato no registrado: " + path, e));
        }
    }

    private Mono<Long> crearFuenteEstatica(String path) {
        return this.solicitarAgregacion()
                .map(lastId -> {
                    Long newId = lastId + 1;

                    FuenteEstatica fuente = null;
                    try {
                        fuente = new FuenteEstatica(path, newId);
                    } catch (ArchivoInvalidoException e) {
                        throw new RuntimeException(e);
                    }
                    this.pathRepository.guardarDiccionarioPath(newId, fuente);

                    return newId;
                });
    }

    private Mono<Long> solicitarAgregacion() {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/lastId").build())
                .retrieve()
                .bodyToMono(Long.class);
    }
}


