package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.ubicacion.ProvinciaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.ubicacion.UbicacionInputDTO;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Builder
@Data
public class HechoInputDTO {
    private Long id;
    private LocalDateTime fechaAcontecimiento;
    private CategoriaInputDTO categoria;
    private ProvinciaInputDTO provincia;
    private FuenteInputDTO fuenteDTO;

    // Jackson va a mapear "ubicación" directamente a este métdo
    @JsonProperty("ubicacion")
    private void unpackProvincia(UbicacionInputDTO ubicacion) {
        if (ubicacion != null && ubicacion.getLocalidad() != null 
            && ubicacion.getLocalidad().getMunicipio() != null 
            && ubicacion.getLocalidad().getMunicipio().getProvincia() != null) {
            this.provincia = ubicacion.getLocalidad()
                    .getMunicipio()
                    .getProvincia();
        }
        // Si alguno de los valores es null, provincia permanece null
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
