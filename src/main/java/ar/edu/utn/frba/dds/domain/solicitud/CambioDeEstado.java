package ar.edu.utn.frba.dds.domain.solicitud;

import ar.edu.utn.frba.dds.domain.personas.Administrador;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CambioDeEstado {
    private EstadoSolicitud estado;
    private LocalDateTime tiempoDeEstado;
    Administrador administrador;


    public static CambioDeEstado crearCon(EstadoSolicitud estado, Administrador administrador) {
        return CambioDeEstado
                .builder()
                .administrador(administrador)
                .estado(estado)
                .tiempoDeEstado(LocalDateTime.now())
                .build();
    }

    public static CambioDeEstado crearCon(EstadoSolicitud estado) {
        return CambioDeEstado
                .builder()
                .estado(estado)
                .tiempoDeEstado(LocalDateTime.now())
                .build();
    }
}
