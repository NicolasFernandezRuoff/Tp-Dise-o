package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.MetaMapa.exceptions.ArchivoInvalidoException;
import ar.edu.utn.frba.dds.metaMapa.models.Lector.FuenteEstatica;
import ar.edu.utn.frba.dds.MetaMapa.fuentes.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.Lector.LectorArchivoStrategy;
import ar.edu.utn.frba.dds.metaMapa.models.Lector.LectorCsvStrategy;
import ar.edu.utn.frba.dds.metaMapa.services.IEstaticaService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class EstaticaService implements IEstaticaService {

    @Override
    public Mono<List<HechoOutputDTO>> obternerHehcosEstatica(String pathDataSet) {
        try {
            FuenteEstatica fuente = new FuenteEstatica(pathDataSet);
            LectorCsvStrategy lectorArchivo = new LectorCsvStrategy();
            fuente.setLector(lectorArchivo);
            return fuente.obtenerHechos();

        } catch (ArchivoInvalidoException e) {
            throw new RuntimeException(e);
        }
    }
}
