package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.NotNull;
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
    @NotNull
    @JsonProperty("categoria")
    private String categoria;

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
        
        // Si viene como String simple: "Derrumbe de cerro"
        if (node.isTextual()) {
            return CategoriaInputDTO.builder()
                    .categoria(node.asText())
                    .build();
        }
        
        // Si viene como objeto: {"categoria": "...", "id": ...}
        if (node.isObject()) {
            String categoria = null;
            if (node.has("categoria")) {
                categoria = node.get("categoria").asText();
            }
            
            Long id = null;
            if (node.has("id") && !node.get("id").isNull()) {
                id = node.get("id").asLong();
            }
            
            return CategoriaInputDTO.builder()
                    .categoria(categoria)
                    .id(id)
                    .build();
        }
        
        // Fallback: intentar convertir a String
        return CategoriaInputDTO.builder()
                .categoria(node.asText())
                .build();
    }
}
