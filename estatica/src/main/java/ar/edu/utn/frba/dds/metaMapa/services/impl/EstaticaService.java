package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.MetaMapa.exceptions.ArchivoInvalidoException;
import ar.edu.utn.frba.dds.MetaMapa.validadores.Validador;
import ar.edu.utn.frba.dds.metaMapa.models.Entities.Lector.FuenteEstatica;
import ar.edu.utn.frba.dds.metaMapa.models.Entities.erroresPersonalizados.FormatoInvalido400;
import ar.edu.utn.frba.dds.metaMapa.models.Entities.erroresPersonalizados.Fuente404;
import ar.edu.utn.frba.dds.metaMapa.models.Repository.IHechosRepository;
import ar.edu.utn.frba.dds.metaMapa.models.Repository.IPathRepository;
import ar.edu.utn.frba.dds.metaMapa.models.Utils.IdGenerador;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.Entities.Lector.LectorCsvStrategy;
import ar.edu.utn.frba.dds.metaMapa.services.IEstaticaService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class EstaticaService implements IEstaticaService {
    private IPathRepository pathRepository;
    private IHechosRepository hechosRepository;

    public EstaticaService(IPathRepository pathRepository, IHechosRepository hechosRepository ) {
        this.pathRepository = pathRepository;
        this.hechosRepository = hechosRepository;
    }

    @Override
    public List<HechoOutputDTO> obternerTodosLosHechosDeEstatica(LocalDateTime updateAt) {
        List<HechoOutputDTO> hechos = new ArrayList<>();
        List<Integer> IdsFuentes = this.pathRepository.todosLosPaths();
        for(Integer idFuente : IdsFuentes){
            if (!this.hechosRepository.perteneceLaFuente(idFuente)){
                String path = this.pathRepository.idPorPath(idFuente);
                hechos.addAll(this.obtenerHechosPorPath(path, idFuente));
            }else {
                hechos.addAll(this.hechosRepository.hechosPorIdFuente(idFuente, updateAt));
            }
        }
        return hechos;
    }

    private List<HechoOutputDTO> obtenerHechosPorPath(String path, Integer idFuente) {
        try {
            FuenteEstatica fuente = new FuenteEstatica(path, idFuente);
            LectorCsvStrategy lectorArchivo = new LectorCsvStrategy();
            fuente.setLector(lectorArchivo);
            List<HechoOutputDTO> hechos = fuente.obtenerHechos();
            this.hechosRepository.guardarHechsoPorIdFuente(idFuente, hechos);
            return hechos;
        } catch (ArchivoInvalidoException e) {
        throw new RuntimeException(e);
    }

    }

    @Override
    public List<HechoOutputDTO> obtenerHechosPorFuente(Integer id, LocalDateTime updateAt){
       if (this.hechosRepository.perteneceLaFuente(id)){ return this.hechosRepository.hechosPorIdFuente(id, updateAt);} // Retorno si lo tengo en el diccionario
        if (this.pathRepository.tienePathLaFuente(id)){
        String path = this.pathRepository.idPorPath(id);
            return this.obtenerHechosPorPath(path, id);
        }else {
            throw new Fuente404("Fuente no encontrada al idPorPath: ");
        }

    }

    @Override
    public String agregarPath(String path) {
        try {
            Validador.esArchivoCsv(path); //valida si el path es legible
            int id = IdGenerador.generarFuenteId();
            this.pathRepository.guardarDiccionarioPath(id, path);
            return "IdFuente: " + id + "\n";
        } catch (ArchivoInvalidoException e) {
            throw new FormatoInvalido400("El archivo se tiene un formato registrado: " + path, e);
        }

    }
}
