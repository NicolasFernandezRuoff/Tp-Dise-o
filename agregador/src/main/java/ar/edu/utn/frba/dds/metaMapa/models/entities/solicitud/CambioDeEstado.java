package ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
public class CambioDeEstado {
    private final EstadoSolicitud estado;
    private final LocalDateTime tiempoDeEstado;
    private Long idAdmin;

    private CambioDeEstado(Builder builder) {
        this.estado = builder.estado;
        this.tiempoDeEstado = LocalDateTime.now();
        // this.administrador = builder.administrador;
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
