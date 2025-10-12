package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public record GeorefLocalidad (String nombre,
                               Centroide centroide,
                               GeorefMunicipio municipio,
                               GeorefProvincia provincia) {}