package ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name="cambio_estado")
public class CambioDeEstado {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name="estado")
    private EstadoSolicitud estado;

    @Column(name="fecha_cambio")
    private LocalDateTime fechaCambio;

    @Column(name="admin_id")
    private Long idAdmin; // Etiqueta que referencia a otra bdd

    @ManyToOne
    @JoinColumn(name="solicitud_id", referencedColumnName = "id")
    private SolicitudDeEliminacion solicitud;

    private CambioDeEstado(Builder builder) {
        this.estado = builder.estado;
        this.fechaCambio = builder.fechaCambio != null ? builder.fechaCambio : LocalDateTime.now();
        this.idAdmin = builder.idAdmin;
        this.solicitud = builder.solicitud;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private EstadoSolicitud estado;
        private Long idAdmin;
        private SolicitudDeEliminacion solicitud;
        private LocalDateTime fechaCambio;

        public Builder estado(EstadoSolicitud estado) {
            this.estado = estado;
            return this;
        }

        public Builder fechaCambio(LocalDateTime fechaCambio) {
            this.fechaCambio = fechaCambio;
            return this;
        }

        public Builder solicitud(SolicitudDeEliminacion solicitud) {
            this.solicitud = solicitud;
            return this;
        }

        public Builder administrador(Long idAdmin) {
            this.idAdmin = idAdmin;
            return this;
        }

        public CambioDeEstado build() {
            return new CambioDeEstado(this);
        }
    }
}
