package ar.edu.utn.frba.dds.metaMapa.service.fixes.impl.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.LocalidadDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.MunicipioDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.ProvinciaDTO;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ubicacion.IUbicacionService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ubicacion.ILocalidadService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ubicacion.IMunicipioService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ubicacion.IProvinciaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;

@Service
public class UbicacionFachadaService implements IUbicacionService {
    private final IProvinciaService provinciaService;
    private final ILocalidadService localidadService;
    private final IMunicipioService municipioService;
    private final String agregadorUrl;

    public UbicacionFachadaService(IProvinciaService provinciaService,
                                   ILocalidadService localidadService,
                                   IMunicipioService municipioService,
                                   @Value("${agregador.service.url}") String agregadorUrl) {
        this.provinciaService = provinciaService;
        this.localidadService = localidadService;
        this.municipioService = municipioService;
        this.agregadorUrl = agregadorUrl;
    }

    public List<ProvinciaDTO> getProvincias() {
        return this.provinciaService.getProvincias(agregadorUrl);
    }

    public List<MunicipioDTO> getMunicipios() {
        return this.municipioService.getMunicipios(agregadorUrl);
    }

    public List<LocalidadDTO> getLocalidades() {
        return this.localidadService.getLocalidades(agregadorUrl);
    }
}
