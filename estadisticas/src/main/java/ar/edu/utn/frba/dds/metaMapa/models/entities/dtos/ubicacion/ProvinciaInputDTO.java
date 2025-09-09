package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.ubicacion.Provincia;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class ProvinciaInputDTO {
    private String nombre;
    private Long id;

    public Provincia fromEntity() {
        return new Provincia(this.id, this.nombre);
    }
}
