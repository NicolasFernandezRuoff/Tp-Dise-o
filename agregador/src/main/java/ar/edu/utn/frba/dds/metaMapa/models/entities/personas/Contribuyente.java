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
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long contr_id;

    @Column(unique=true)
    private String nombre;

    @Column(unique=true)
    private String apellido;

    @Column
    private LocalDate fechaNacimiento;

    @Column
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