package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GeorefUbicacion(
        GeorefProvincia provincia,
        String municipio,
        GeorefDepartamento departamento
) {}
