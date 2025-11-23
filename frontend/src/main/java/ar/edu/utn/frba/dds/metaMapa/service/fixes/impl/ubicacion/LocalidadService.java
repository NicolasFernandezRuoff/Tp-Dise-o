package ar.edu.utn.frba.dds.metaMapa.service.fixes.impl.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.LocalidadDTO;
import ar.edu.utn.frba.dds.metaMapa.service.WebApiCallerService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ubicacion.ILocalidadService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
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

    public List<LocalidadDTO> getLocalidades(String agregacionUrl, String municipio) {
        String url = agregacionUrl + localidadesUrl;
        if (municipio != null && !municipio.isEmpty()) {
            url += "?municipio=" + municipio;
        }
        return webApiCallerService.getListPublic(url, LocalidadDTO.class);
    }
}
