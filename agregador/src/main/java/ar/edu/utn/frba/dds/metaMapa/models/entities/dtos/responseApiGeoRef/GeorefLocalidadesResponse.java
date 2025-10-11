package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record GeorefLocalidadesResponse(List<GeorefLocalidad> localidades) {
}
