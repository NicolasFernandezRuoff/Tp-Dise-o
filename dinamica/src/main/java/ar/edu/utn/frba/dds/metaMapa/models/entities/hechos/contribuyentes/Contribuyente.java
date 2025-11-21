package ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.contribuyentes;

import ar.edu.utn.frba.dds.metaMapa.models.entities.Permisos;
import ar.edu.utn.frba.dds.metaMapa.models.entities.Rol;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@Entity
@Table(name = "contribuyente")
public class Contribuyente {

    @Id
    // NO usar @GeneratedValue - el ID viene de auth-sso (fuente de verdad)
    private Long idContribuyente;

    @Column
    private String nombre;

    @Column
    private String apellido;

    @Column
    private String email;

    @Column
    private String contraseña;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Rol rol;

    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    private List<Permisos> permisos = new ArrayList<>();


}
