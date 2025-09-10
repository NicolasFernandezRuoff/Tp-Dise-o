package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.models.MapperEstatica.MapperEstatica;
import ar.edu.utn.frba.dds.metaMapa.models.MapperEstatica.dto.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.lector.FuenteEstatica;
import ar.edu.utn.frba.dds.metaMapa.models.entities.lector.LectorArchivoStrategy;
import ar.edu.utn.frba.dds.metaMapa.models.entities.lector.LectorCsvStrategy;
import ar.edu.utn.frba.dds.metaMapa.models.entities.lector.TipoLector;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ArchivoInvalidoException;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ErrorDeAcceso;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.RecursoNoEnocontrado;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.validaciones;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechosRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IPathRepository;
import ar.edu.utn.frba.dds.metaMapa.models.utils.IdGenerador;
import ar.edu.utn.frba.dds.metaMapa.services.IEstaticaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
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
        List<FuenteEstatica> fuentes = this.pathRepository.todasLasFuentes();
        for (FuenteEstatica fuente : fuentes) {
            if (!this.hechosRepository.perteneceLaFuente(fuente.getId())) {
                String path = this.pathRepository.idPorPath(fuente.getId());
                hechos.addAll(this.obtenerHechosPorPath(path, fuente.getId()));
            } else {
                hechos.addAll(this.hechosRepository.hechosPorIdFuente(fuente.getId(), updateAt));
            }
        }
        return hechos.stream().map(MapperEstatica::hechoToHechoDTO).toList();
    }

    private List<Hecho> obtenerHechosPorPath(String path, Long idFuente) {
        FuenteEstatica fuenteEstatica = this.pathRepository.getFuente(idFuente);
        List<Hecho> hechos = fuenteEstatica.obtenerHechos();
        this.hechosRepository.guardarHechsoPorIdFuente(idFuente, hechos);
        return hechos;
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
    public Mono<String> agregarPath(FilePart file, TipoLector tipoLector) {
        return guardarFile(file)
                .flatMap(pathRelativo ->
                        Mono.fromCallable(() -> {
                                    validaciones.esArchivoCsv(pathRelativo);

                                    return crearFuenteEstatica(pathRelativo, tipoLector);
                                })
                                .subscribeOn(Schedulers.boundedElastic())
                )
                .map(id -> "IdFuente: " + id + "\n")
                .onErrorMap(ArchivoInvalidoException.class,
                        e -> new ErrorDeAcceso("El archivo tiene un formato no registrado: " + file.filename(), e)
                );
    }


    private Mono<String> guardarFile(FilePart file) {
        return Mono.fromCallable(() -> {
                    java.nio.file.Path carpeta = Paths.get("estatica/src/main/resources/file/");
                    if (!Files.exists(carpeta)) {
                        Files.createDirectories(carpeta);
                    }

                    // nombre limpio
                    String safeName = file.filename().replaceAll("[^a-zA-Z0-9._-]", "_");
                    java.nio.file.Path destino = carpeta.resolve(safeName);

                    return destino;
                })
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(dest -> file.transferTo(dest.toFile())
                        .thenReturn("estatica/src/main/resources/file/" + dest.getFileName()));
    }


    private Long crearFuenteEstatica(String pathRelativo, TipoLector tipoLector) throws ArchivoInvalidoException {
        FuenteEstatica fuente = new FuenteEstatica(pathRelativo, tipoLector);
        fuente.setLector(crearLectorPara(tipoLector));
        this.pathRepository.guardarDiccionarioPath(fuente);
        return fuente.getId();
    }


    private LectorArchivoStrategy crearLectorPara(TipoLector tipoLector) throws ArchivoInvalidoException {
        switch (tipoLector) {
            case CSV:
                return new LectorCsvStrategy();
            default:
                throw new ArchivoInvalidoException("No existe lector para el tipo: " + tipoLector);
        }
    }
}


