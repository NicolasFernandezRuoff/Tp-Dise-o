package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Provincia;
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
    // private ProvinciaInputDTO provincia;
    private FuenteInputDTO fuenteDTO;
/*
    // Jackson va a mapear "ubicación" directamente a este métdo
    @JsonProperty("ubicacion")
    private void unpackProvincia(UbicacionInputDTO ubicacion) {
        this.provincia = ubicacion.getLocalidad()
                .getMunicipio()
                .getProvincia();
    }
*/
    public Hecho fromEntity() {
        return Hecho.builder()
                //.provincia(this.provincia.fromEntity())
                .categoria(this.categoria.fromEntity())
                .fechaAcontecimiento(this.fechaAcontecimiento)
                .id(this.id)
                .fuente(this.fuenteDTO.fromEntity())
                .build();
    }
}
