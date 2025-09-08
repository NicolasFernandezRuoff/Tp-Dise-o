package ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.CampoObligatorioException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.personas.Contribuyente;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import smile.validation.metric.ContingencyTable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name="solicitud_eliminacion")
public class SolicitudDeEliminacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name="id_hecho", referencedColumnName = "id")
    private Hecho hecho;

    @Column(name="motivo_eliminacion", length=500)
    private String motivoDeEliminacion;

    public static int caracteresMinimos = 500; // Static para test

    @OneToMany(mappedBy = "solicitud")
    private List<CambioDeEstado> cambiosDeEstado;

    @OneToOne
    @JoinColumn(name = "contr_id")
    private Contribuyente contribuyente; // Si es nulo es anonimo

    private Long idContribuyente;

    public SolicitudDeEliminacion(Hecho hecho, // ← Cambiado de Long a Hecho
                                  String motivoDeEliminacion,
                                  Long idContribuyente) throws CampoObligatorioException {

        if(motivoDeEliminacion.length() < caracteresMinimos)
            throw new CampoObligatorioException(motivoDeEliminacion);

        this.cambiosDeEstado = new ArrayList<>();
        cambiosDeEstado.add(CambioDeEstado.builder()
                .estado(EstadoSolicitud.PENDIENTE)
                .build());

        this.hecho = hecho; // ← Cambiado de idHecho a hecho
        this.motivoDeEliminacion = motivoDeEliminacion;
        this.idContribuyente = idContribuyente;
    }

    public void agregarCambioDeEstado(CambioDeEstado estado) {
        cambiosDeEstado.add(estado);
    }

    public CambioDeEstado estadoReciente(){
        return cambiosDeEstado.get(cambiosDeEstado.size() - 1);
    }
}