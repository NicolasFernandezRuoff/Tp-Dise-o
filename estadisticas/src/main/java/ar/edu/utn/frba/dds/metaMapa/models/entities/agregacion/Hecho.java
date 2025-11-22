package ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Setter
@Getter
@Builder
@AllArgsConstructor
@ToString
public class Hecho {
    private final Long id;
    private final LocalDateTime fechaAcontecimiento;
    private final Categoria categoria;
    private final Fuente fuente;
    private final Provincia provincia;

    public Integer getHora() {
        if (fechaAcontecimiento != null) {
            return fechaAcontecimiento.getHour();
        }
        // Si no hay fecha de acontecimiento, usar la hora actual, pero siempre deberia tener
        return LocalDateTime.now().getHour();
    }

    public String getNombreProvincia() {
        if (provincia != null) {
            return provincia.getNombre();
        }
        return null;
    }
}
