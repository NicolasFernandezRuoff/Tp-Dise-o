package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.ubicacion.Provincia;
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
    private Categoria categoria;
    private Fuente fuente;
    private Provincia provincia;

    // Jackson va a mapear "ubicacion" directamente a este método
    @JsonProperty("ubicacion")
    private void unpackProvincia(UbicacionInputDTO ubicacion) {
        ProvinciaInputDTO provDTO = ubicacion.getLocalidad()
                .getMunicipio()
                .getProvincia();
        this.provincia = provDTO.fromEntity();
    }
}
