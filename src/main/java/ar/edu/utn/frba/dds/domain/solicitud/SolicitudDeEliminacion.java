package ar.edu.utn.frba.dds.domain.solicitud;

import ar.edu.utn.frba.dds.domain.fuentes.Fuente;
import ar.edu.utn.frba.dds.domain.hechos.Hecho;
import lombok.Setter;

import java.util.Objects;

public class SolicitudDeEliminacion {
    private final Hecho hecho;
    private String texto;
    private final int caracteresMinimos = 500;

    @Setter
    private EstadoSolicitud estado;

    public SolicitudDeEliminacion(Hecho hecho, String texto) {
        if(Objects.isNull(hecho) || Objects.isNull(texto) || texto.length() > caracteresMinimos) {
            throw new IllegalArgumentException("Entrada de datos inválida");
        }
        //Lo guardo la informacion asociada a la solicitud de eliminacion
        this.hecho = hecho;
        this.texto = texto;

        //Llamo al hecho para que le avise a la fuente que el hecho tiene asociada que agregue el hecho a la lista de eliminados
        hecho.notificacionDeEliminacion();
    }


}