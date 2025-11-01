package ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.CampoObligatorioException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.personas.Contribuyente;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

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

    @OneToMany(mappedBy = "solicitud", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CambioDeEstado> cambiosDeEstado = new ArrayList<>();

    @OneToOne
    @JoinColumn(name = "contr_id")
    private Contribuyente contribuyente; // Si es nulo es anonimo

    @Column(name = "id_contribuyente")
    private Long idContribuyente; // Guardamos el ID aunque el contribuyente no exista en BD del agregador

    public SolicitudDeEliminacion(Hecho hecho, // ← Cambiado de Long a Hecho
                                  String motivoDeEliminacion,
                                  Long idContribuyente) throws CampoObligatorioException {
        if(motivoDeEliminacion.length() < caracteresMinimos)
            throw new CampoObligatorioException(motivoDeEliminacion);

        this.hecho = hecho;
        this.motivoDeEliminacion = motivoDeEliminacion;
        this.idContribuyente = idContribuyente;
    }

    public void agregarCambioDeEstado(CambioDeEstado estado) {
        cambiosDeEstado.add(estado);
    }

    public CambioDeEstado estadoReciente() {
        if (cambiosDeEstado.isEmpty()) {
            return null;
        }

        return cambiosDeEstado.stream()
                .max(Comparator.comparing(CambioDeEstado::getFechaCambio))
                .orElse(null);
    }
}