package ar.edu.utn.frba.dds.domain.solicitud;

import ar.edu.utn.frba.dds.domain.hechos.Hecho;
import lombok.Setter;

import java.util.Objects;

public class SolicitudDeEliminacion {
    private final Hecho hecho;
    private String texto;
    private final int caracteresMinimos = 500;
    @Setter
    private Estado estado;

    public SolicitudDeEliminacion(Hecho hecho, String texto) {
        if(Objects.isNull(hecho) || Objects.isNull(texto) || texto.length() < caracteresMinimos)
            throw new IllegalArgumentException("Entrada de datos inválida");
        this.hecho = hecho;
        this.texto = texto;
    }

}