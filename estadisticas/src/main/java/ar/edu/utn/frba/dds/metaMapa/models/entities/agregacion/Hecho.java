package ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Setter
@Getter
@Builder
@ToString
public class Hecho {
    private final Long id;
    private final LocalDateTime fechaAcontecimiento;
    private final Categoria categoria;
    private final Fuente fuente;
    //private final Provincia provincia;

    public Integer getHora() {
        return LocalDateTime.now().getHour();
    }

//    public String getNombreProvincia() {
//        return provincia.getNombre();
//    }
}
