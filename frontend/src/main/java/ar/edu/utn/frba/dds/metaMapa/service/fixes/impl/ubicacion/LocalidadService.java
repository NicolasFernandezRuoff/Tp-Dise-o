package ar.edu.utn.frba.dds.metaMapa.service.fixes.impl.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.LocalidadDTO;
import ar.edu.utn.frba.dds.metaMapa.service.WebApiCallerService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ubicacion.ILocalidadService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LocalidadService implements ILocalidadService {
    private final WebApiCallerService webApiCallerService;
    private final String localidadesUrl;

    public LocalidadService(WebApiCallerService webApiCallerService,
                            @Value("${localidad.url}") String localidadesUrl) {
        this.webApiCallerService = webApiCallerService;
        this.localidadesUrl = localidadesUrl;
    }

    public List<LocalidadDTO> getLocalidades(String agregacionUrl) {
        String urlCompleta = agregacionUrl.concat(localidadesUrl);
        return webApiCallerService.getListPublic(urlCompleta, LocalidadDTO.class);
    }
}
