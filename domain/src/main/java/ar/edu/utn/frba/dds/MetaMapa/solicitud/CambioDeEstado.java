package ar.edu.utn.frba.dds.MetaMapa.solicitud;

import lombok.Setter;
import ar.edu.utn.frba.dds.MetaMapa.personas.Administrador;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class CambioDeEstado {
    private EstadoSolicitud estado;
    private LocalDateTime tiempoDeEstado;
    private Administrador administrador;

    private CambioDeEstado(Builder builder) {
        this.estado = builder.estado;
        this.tiempoDeEstado = LocalDateTime.now();
        this.administrador = builder.administrador;
    }

    public static Builder builder() {
        return new Builder();
    }
    public static class Builder {
        private EstadoSolicitud estado;
        private Administrador administrador;

        public Builder estado(EstadoSolicitud estado) {
            this.estado = estado;
            return this;
        }
        public Builder administrador(Administrador administrador) {
            this.administrador = administrador;
            return this;
        }

        public CambioDeEstado build() {
            return new CambioDeEstado(this);
        }
    }
}
