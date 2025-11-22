package ar.edu.utn.frba.dds.metaMapa.models.entities.personas;


import ar.edu.utn.frba.dds.metaMapa.models.repositories.converters.ContraseniaAttributeConverter;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.Period;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "contribuyente")

public class Contribuyente {

    @Id
    // NO usar @GeneratedValue - el ID viene de auth-sso (fuente de verdad)
    private Long contr_id;

    private String nombre;

    private String apellido;

    @Column
    private LocalDate fechaNacimiento;

    @Column(unique = true)
    private String email;

    @Convert(converter = ContraseniaAttributeConverter.class)
    private String contrasenia;

    @Column
    private boolean esAdmin;

    public int getEdad() {
        // Period es representa la diferencia entre 2 fechas sin tener en cuenta horas y minutos
        return Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }

}