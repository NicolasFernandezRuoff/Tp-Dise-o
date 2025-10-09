package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.IMunicipioController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.MunicipioOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IMunicipioRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.elasticSearch.MunicipioSearchService;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.adapters.MunicipiosAdapterGeoref;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("api/agregacion/municipios")
public class MunicipioController implements IMunicipioController {

    private final IMunicipioRepository municipioRepository;
    private final MunicipiosAdapterGeoref municipiosAdapterGeoref;
    private final MunicipioSearchService municipioSearchService;

    public MunicipioController(IMunicipioRepository municipioRepository, MunicipiosAdapterGeoref municipiosAdapterGeoref, MunicipioSearchService municipioSearchService) {
        this.municipioRepository = municipioRepository;
        this.municipiosAdapterGeoref = municipiosAdapterGeoref;
        this.municipioSearchService = municipioSearchService;
    }

    @Override
    @PostMapping
    public Flux<MunicipioOutputDTO> uploadMunicipios() {

    }

}
