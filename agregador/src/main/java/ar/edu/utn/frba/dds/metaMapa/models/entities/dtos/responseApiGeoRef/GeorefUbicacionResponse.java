package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GeorefUbicacionResponse(GeorefUbicacion ubicacion) {
    public class UbicacionResponse {
    }
}