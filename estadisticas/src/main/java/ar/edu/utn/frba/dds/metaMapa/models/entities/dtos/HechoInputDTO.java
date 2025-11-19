package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.ubicacion.ProvinciaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.ubicacion.UbicacionInputDTO;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.Builder;
import lombok.Data;

import java.io.IOException;
import java.time.LocalDateTime;

@Builder
@Data
public class HechoInputDTO {
    @JsonProperty("idHecho")
    private Long id;
    private LocalDateTime fechaAcontecimiento;
    
    @JsonDeserialize(using = CategoriaInputDTODeserializer.class)
    private CategoriaInputDTO categoria;
    
    private ProvinciaInputDTO provincia;
    private FuenteInputDTO fuenteDTO;

    static class CategoriaInputDTODeserializer extends JsonDeserializer<CategoriaInputDTO> {
        @Override
        public CategoriaInputDTO deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
            JsonNode node = p.getCodec().readTree(p);
            
            if (node.isTextual()) {
                return CategoriaInputDTO.builder()
                        .nombre(node.asText())
                        .build();
            } else if (node.isObject()) {
                String nombre = node.has("categoria") ? node.get("categoria").asText() : 
                               node.has("nombre") ? node.get("nombre").asText() : null;
                Long id = node.has("id") ? node.get("id").asLong() : null;
                return CategoriaInputDTO.builder()
                        .nombre(nombre)
                        .id(id)
                        .build();
            }
            return null;
        }
    }

    @JsonProperty("ubicacion")
    private void unpackProvincia(UbicacionInputDTO ubicacion) {
        if (ubicacion != null && ubicacion.getLocalidad() != null 
            && ubicacion.getLocalidad().getMunicipio() != null 
            && ubicacion.getLocalidad().getMunicipio().getProvincia() != null) {
            this.provincia = ubicacion.getLocalidad()
                    .getMunicipio()
                    .getProvincia();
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
