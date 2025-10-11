package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef;


import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Provincia;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public record GeorefMunicipio(String nombre,
                              Centroide centroide,
                              GeorefProvincia provincia) {
}
