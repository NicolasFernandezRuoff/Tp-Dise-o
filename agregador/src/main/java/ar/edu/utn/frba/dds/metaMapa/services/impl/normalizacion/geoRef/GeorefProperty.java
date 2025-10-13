package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "apigeoref.api")
@Getter
@Setter
public class GeorefProperty  {

    private String baseUrl;
    private String urlUbicacion;
    private String urlProvincias;
    private String urlMunicipios;
    private String urlLocalidades;

}