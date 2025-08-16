package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.Mapper;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.lector.FuenteEstatica;
import ar.edu.utn.frba.dds.metaMapa.models.entities.lector.LectorCsvStrategy;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ArchivoInvalidoException;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ErrorDeAcceso;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.RecursoNoEnocontrado;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.validaciones;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechosRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IPathRepository;
import ar.edu.utn.frba.dds.metaMapa.models.utils.IdGenerador;
import ar.edu.utn.frba.dds.metaMapa.services.IEstaticaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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
        System.out.println(baseUrl);
        this.pathRepository = pathRepository;
        this.hechosRepository = hechosRepository;
        this.webClient = WebClient.builder().baseUrl(baseUrl + pushBase).build();
    }

    @Override
    public List<HechoDTO> obternerTodosLosHechosDeEstatica(LocalDateTime updateAt) {
        List<Hecho> hechos = new ArrayList<>();
        List<Long> IdsFuentes = this.pathRepository.todosLosPaths();
        for(Long idFuente : IdsFuentes){
            if (!this.hechosRepository.perteneceLaFuente(idFuente)){
                String path = this.pathRepository.idPorPath(idFuente);
                hechos.addAll(this.obtenerHechosPorPath(path, idFuente));
            }else {
                hechos.addAll(this.hechosRepository.hechosPorIdFuente(idFuente, updateAt));
            }
        }
        return hechos.stream().map(Mapper::hechoToHechoDTO).toList();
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
    public List<HechoDTO> obtenerHechosPorFuente(Long id, LocalDateTime updateAt){
       if (this.hechosRepository.perteneceLaFuente(id)) {
           List<Hecho> hechos = this.hechosRepository.hechosPorIdFuente(id, updateAt);
           return hechos.stream().map(Mapper::hechoToHechoDTO).toList(); // Retorno si lo tengo en el diccionario
       }
        if (this.pathRepository.tienePathLaFuente(id)){
            String path = this.pathRepository.idPorPath(id);
            List<Hecho> hechos = this.obtenerHechosPorPath(path, id);
            return hechos.stream().map(Mapper::hechoToHechoDTO).toList();
        }else {
            throw new RecursoNoEnocontrado("Fuente no encontrada al idPorPath: ");
        }

    }

    @Override
    public String agregarPath(String path) {
        try {
            validaciones.esArchivoCsv(path); //valida si el path es legible
            Long id = IdGenerador.generarFuenteId();
            this.crearFuenteEstatica(id, path);

            return "IdFuente: " + id + "\n";
        } catch (ArchivoInvalidoException e) {
            throw new ErrorDeAcceso("El archivo se tiene un formato registrado: " + path);
        }

    }

    @Override
    public Mono<Void> pushBaseFuente(Long idFuente, String path) throws ArchivoInvalidoException {
        this.crearFuenteEstatica(idFuente, path);
        FuenteDTO fuente = Mapper.fuenteToFuenteDTO(idFuente, "api/estaticas/fuentes/", OrigenHecho.ESTATICA);
        return webClient.post()
                .bodyValue(fuente)
                .retrieve()
                .bodyToMono(Void.class)
                .doOnError(error -> System.err.println("Error al hacer POST: " + error.getMessage()));

    }

    private Void crearFuenteEstatica(Long id,String path) throws ArchivoInvalidoException {
        FuenteEstatica fuente = new FuenteEstatica(path, id);
        this.pathRepository.guardarDiccionarioPath(id, fuente);
        return null;
    }
}
