package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.IOException;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonDeserialize(using = CategoriaInputDTO.CategoriaDeserializer.class)
public class CategoriaInputDTO {
    @JsonProperty("categoria")
    private String nombre;
    private Long id;

    // Deserializador personalizado para manejar String o Objeto
    public static class CategoriaDeserializer extends JsonDeserializer<CategoriaInputDTO> {
        @Override
        public CategoriaInputDTO deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
            JsonNode node = p.getCodec().readTree(p);
            return fromJson(node);
        }
    }

    // Método para deserializar desde String simple o objeto JSON
    public static CategoriaInputDTO fromJson(JsonNode node) {
        if (node == null || node.isNull()) {
            return null;
        }
        
        // Si viene como String simple: "Crisis hídrica"
        if (node.isTextual()) {
            return CategoriaInputDTO.builder()
                    .nombre(node.asText())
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
        
        // Fallback: intentar convertir a String
        return CategoriaInputDTO.builder()
                .nombre(node.asText())
                .build();
    }

    public Categoria fromEntity() {
        Categoria categoria = new Categoria(nombre);
        if (id != null) {
            categoria.setId(id);
        }
        return categoria;
    }
}
