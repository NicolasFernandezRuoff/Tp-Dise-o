package ar.edu.utn.frba.dds.metaMapa.service.fixes.impl;

import ar.edu.utn.frba.dds.metaMapa.models.ModelColeccionVO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltroColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionAgregacion;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IColeccionService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ubicacion.IUbicacionService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.ICategoriaService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class ColeccionService implements IColeccionService {
    private final IUbicacionService ubicacionService;
    private final ICategoriaService categoriaService;

    public ColeccionService(IUbicacionService ubicacionService, ICategoriaService categoriaService) {
        this.ubicacionService = ubicacionService;
        this.categoriaService = categoriaService;
    }


    @Override
    public Mono<ModelColeccionVO> findById(Long idColeccion, FiltroColeccionDTO filtros) {
        return null;
    }

    @Override
    public Mono<ColeccionAgregacion> crearColeccion(ColeccionDTO nuevaColeccion) {
        return null;
    }
}
