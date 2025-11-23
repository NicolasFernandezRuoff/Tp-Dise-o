package ar.edu.utn.frba.dds.metaMapa.service.fixes.impl.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.MunicipioDTO;
import ar.edu.utn.frba.dds.metaMapa.service.WebApiCallerService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ubicacion.IMunicipioService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class MunicipioService implements IMunicipioService {
    private final WebApiCallerService webApiCallerService;
    private final String municipiosUrl;

    public MunicipioService(WebApiCallerService webApiCallerService,
                            @Value("${municipio.url}") String municipiosUrl) {
        this.webApiCallerService = webApiCallerService;
        this.municipiosUrl = municipiosUrl;
    }

    public List<MunicipioDTO> getMunicipios(String agregacionUrl, String provincia) {
        String url = agregacionUrl + municipiosUrl;
        if (provincia != null && !provincia.isEmpty()) {
            url += "?provincia=" + provincia;
        }
        return webApiCallerService.getListPublic(url, MunicipioDTO.class);
    }
}
