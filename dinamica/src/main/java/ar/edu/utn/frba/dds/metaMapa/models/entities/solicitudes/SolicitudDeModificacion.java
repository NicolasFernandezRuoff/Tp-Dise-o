package ar.edu.utn.frba.dds.metaMapa.models.entities.solicitudes;


import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "solicitud_de_modificacion")
public class SolicitudDeModificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="idContribuyente")
    private Long idContribuyente;

    @OneToOne
    @JoinColumn(name = "id_hecho")
    private Hecho idHecho;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "id_hecho_a_modificar")
    private HechoPropuesto hechoAModificar;

    @OneToMany(mappedBy = "solicitud", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CambioEstadoSolicitud> cambiosDeEstado = new ArrayList<>();

    public void agregarCambioDeEstado(CambioEstadoSolicitud cambio) {
        cambiosDeEstado.add(cambio);
    }

    public CambioEstadoSolicitud estadoReciente() {
        if (cambiosDeEstado.isEmpty()) {
            return null;
        }

        return cambiosDeEstado.stream()
                .max(Comparator.comparing(CambioEstadoSolicitud::getFecha))
                .orElse(null);
    }
}
