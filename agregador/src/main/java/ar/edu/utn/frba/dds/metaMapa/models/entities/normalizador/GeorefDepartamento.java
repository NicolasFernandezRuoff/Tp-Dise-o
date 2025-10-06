package ar.edu.utn.frba.dds.metaMapa.models.entities.normalizador;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GeorefDepartamento(String name) {
}