package ar.edu.utn.frba.dds.metaMapa.service.fixes.impl.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.ProvinciaDTO;
import ar.edu.utn.frba.dds.metaMapa.service.WebApiCallerService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ubicacion.IProvinciaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProvinciaService implements IProvinciaService {
    private final WebApiCallerService webApiCallerService;
    private final String provinciasUrl;

    public ProvinciaService(WebApiCallerService webApiCallerService,
                            @Value("${provincia.url}") String provinciasUrl) {
        this.webApiCallerService = webApiCallerService;
        this.provinciasUrl = provinciasUrl;
    }

    public List<ProvinciaDTO> getProvincias(String agregacionUrl) {
        String urlCompleta = agregacionUrl.concat(provinciasUrl);
        return webApiCallerService.getListPublic(urlCompleta, ProvinciaDTO.class);
    }
}
