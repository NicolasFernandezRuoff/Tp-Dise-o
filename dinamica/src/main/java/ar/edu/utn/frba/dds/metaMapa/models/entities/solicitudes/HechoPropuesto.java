package ar.edu.utn.frba.dds.metaMapa.models.entities.solicitudes;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicaciones.Ubicacion;
import jakarta.persistence.*;
import jakarta.persistence.Id;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "hecho_propuesto")
public class HechoPropuesto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String titulo;

    @Column
    private String descripcion;

    @Column
    private String categoria;

    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "id_ubicacion")
    private Ubicacion ubicacion;

    @Column
    private LocalDateTime fechaAcontecimiento;

    @Column
    private LocalDateTime fechaAlta;


    @Column
    private OrigenHecho origen;


    @Column
    private Long idContribuyente;

    @Column
    private boolean eliminado;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "multimedia_propuesta", joinColumns = @JoinColumn(name = "multimedia_id", referencedColumnName = "id"))
    private List<String> multimedia;


    @Column
    private Long idFuente;

    @Column
    private LocalDateTime updateAt;
}