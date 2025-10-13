package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record GeorefUbicacion(
        GeorefProvincia provincia,
        GeorefMunicipio municipio,
        GeorefDepartamento departamento
) {}
