package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.ubicacion.ProvinciaInputDTO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.Builder;
import lombok.Data;

import java.io.IOException;
import java.io.IOException;
import java.time.LocalDateTime;

@Builder
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class HechoInputDTO {
    @JsonProperty("idHecho")
    @JsonProperty("idHecho")
    private Long id;
    private LocalDateTime fechaAcontecimiento;

    @JsonProperty("categoria")
    @JsonDeserialize(using = CategoriaDeserializer.class)
    private CategoriaInputDTO categoria;
    
    
    private ProvinciaInputDTO provincia;
    
    @JsonProperty("fuenteDTO")
    private FuenteInputDTO fuenteDTO;
    
    // Deserializador que maneja tanto String como Object para categoría
    public static class CategoriaDeserializer extends JsonDeserializer<CategoriaInputDTO> {
        @Override
        public CategoriaInputDTO deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
            JsonNode node = p.getCodec().readTree(p);
            
            // Manejar null
            if (node == null || node.isNull()) {
                return null;
            }
            
            // Si viene como String simple: "Crisis hídrica"
            if (node.isTextual()) {
                String nombre = node.asText();
                return CategoriaInputDTO.builder()
                        .nombre(nombre)
                        .build();
            }
            
            // Si viene como objeto: {"categoria": "...", "id": ...} o {"nombre": "...", "id": ...}
            if (node.isObject()) {
                String nombre = null;
                if (node.has("categoria")) {
                    nombre = node.get("categoria").asText();
                } else if (node.has("nombre")) {
                    nombre = node.get("nombre").asText();
                }
                
                Long id = null;
                if (node.has("id") && !node.get("id").isNull()) {
                    id = node.get("id").asLong();
                }
                
                return CategoriaInputDTO.builder()
                        .nombre(nombre)
                        .id(id)
                        .build();
            }
            
            // Si no es ni String ni Object, retornar null
            return null;
        }
    }

    // Maneja tanto el formato de entrada normal como el formato del agregador
    @JsonProperty("ubicacion")
    @JsonDeserialize(using = UbicacionDeserializer.class)
    private void setUbicacionData(ProvinciaInputDTO provincia) {
        this.provincia = provincia;
    }
    
    // Deserializador que extrae la provincia del objeto ubicación
    static class UbicacionDeserializer extends JsonDeserializer<ProvinciaInputDTO> {
        @Override
        public ProvinciaInputDTO deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
            JsonNode node = p.getCodec().readTree(p);
            
            if (node == null || node.isNull()) {
                return null;
            }
            
            // Estructura del agregador: ubicacion.localidad.municipio.provincia
            if (node.has("localidad")) {
                JsonNode localidad = node.get("localidad");
                if (localidad != null && !localidad.isNull() && localidad.has("municipio")) {
                    JsonNode municipio = localidad.get("municipio");
                    if (municipio != null && !municipio.isNull() && municipio.has("provincia")) {
                        JsonNode provinciaNode = municipio.get("provincia");
                        if (provinciaNode != null && !provinciaNode.isNull()) {
                            return ProvinciaInputDTO.builder()
                                    .id(provinciaNode.has("id") ? provinciaNode.get("id").asLong() : null)
                                    .nombre(provinciaNode.has("nombre") ? provinciaNode.get("nombre").asText() : null)
                                    .build();
                        }
                    }
                }
            }
            
            return null;
        }
    }

    public Hecho fromEntity() {
        return Hecho.builder()
                .provincia(this.provincia != null ? this.provincia.fromEntity() : null)
                .categoria(this.categoria != null ? this.categoria.fromEntity() : null)
                .fechaAcontecimiento(this.fechaAcontecimiento)
                .id(this.id)
                .fuente(this.fuenteDTO != null ? this.fuenteDTO.fromEntity() : null)
                .build();
    }
}
