package ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.ubicacion.Provincia;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
@Builder
public class Hecho {
    private final Long id;
    private final LocalDateTime fechaAcontecimiento;
    private final Categoria categoria;
    private final Fuente fuente;
    private final Provincia ubicacion;

    public Integer getHora() {
        return LocalDateTime.now().getHour();
    }
}
