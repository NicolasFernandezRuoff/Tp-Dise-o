package ar.edu.utn.frba.dds.metaMapa.service.fixes.impl;

import ar.edu.utn.frba.dds.metaMapa.models.ModelColeccionVO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltroColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.AlgoritmoConsensoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionAgregacion;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IColeccionService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ubicacion.IUbicacionService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IAlgoritmoConsensoService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.ICategoriaService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IHechoService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class ColeccionService implements IColeccionService {
    private final IHechoService hechoService;
    private final IAlgoritmoConsensoService algoritmoDeConsensoService;

    public ColeccionService(IHechoService hechoService,
                            IAlgoritmoConsensoService algoritmoDeConsensoService) {
        this.hechoService = hechoService;
        this.algoritmoDeConsensoService = algoritmoDeConsensoService;
    }

    @Override
    public Flux<ColeccionDTO> buscarTodas(FiltroColeccionDTO filtros) {
        return null;
    }

    @Override
    public Mono<ColeccionAgregacion> crearColeccion(ColeccionDTO nuevaColeccion) {
        return null;
    }

    @Override
    public Flux<HechoInputDTO> obtenerHechosDe(Long idColeccion) {

    }

    @Override
    public Flux<AlgoritmoConsensoDTO> obtenerAlgoritmosConsenso() {
        return algoritmoDeConsensoService.getAlgoritmosConsenso();
    }
}
