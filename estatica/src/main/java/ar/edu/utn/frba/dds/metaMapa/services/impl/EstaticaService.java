package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.MetaMapa.exceptions.ArchivoInvalidoException;
import ar.edu.utn.frba.dds.metaMapa.models.Entities.Lector.FuenteEstatica;
import ar.edu.utn.frba.dds.metaMapa.models.Repository.IPathRepository;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.Entities.Lector.LectorCsvStrategy;
import ar.edu.utn.frba.dds.metaMapa.services.IEstaticaService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class EstaticaService implements IEstaticaService {
    private IPathRepository pathRepository;

    public EstaticaService(IPathRepository pathRepository) {
        this.pathRepository = pathRepository;
    }

    @Override
    public List<HechoOutputDTO> obternerTodosLosHechosDeEstatica() {
        List<HechoOutputDTO> hechos = new ArrayList<>();
        List<Integer> IdsFuentes = this.pathRepository.todosLosPaths();
        for(Integer idFuente : IdsFuentes){
            String path = this.pathRepository.idPorPath(idFuente);
            hechos.addAll(this.obtenerHechosPorPath(path, idFuente));
        }
        return hechos;
    }

    private List<HechoOutputDTO> obtenerHechosPorPath(String path, Integer idFuente) {
        try {
            FuenteEstatica fuente = new FuenteEstatica(path, idFuente);
            LectorCsvStrategy lectorArchivo = new LectorCsvStrategy();
            fuente.setLector(lectorArchivo);
            return fuente.obtenerHechos();
        } catch (ArchivoInvalidoException e) {
        throw new RuntimeException(e);
    }

    }
}
