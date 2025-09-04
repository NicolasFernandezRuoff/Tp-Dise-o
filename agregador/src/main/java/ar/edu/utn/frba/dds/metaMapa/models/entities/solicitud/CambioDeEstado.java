package ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud;

import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacion;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
    private LocalDateTime tiempoDeEstado;

    @Column(name="id_admin")
    private Long idAdmin;

    @ManyToOne
    @JoinColumn(name="id_solicitud", referencedColumnName = "id")
    private SolicitudDeEliminacion solicitud;

    private CambioDeEstado(Builder builder) {
        this.estado = builder.estado;
        this.tiempoDeEstado = LocalDateTime.now();
        this.idAdmin = builder.idAdmin;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private EstadoSolicitud estado;
        private Long idAdmin;

        public Builder estado(EstadoSolicitud estado) {
            this.estado = estado;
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
