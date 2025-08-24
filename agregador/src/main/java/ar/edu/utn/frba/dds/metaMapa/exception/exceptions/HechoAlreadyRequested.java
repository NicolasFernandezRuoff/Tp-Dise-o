package ar.edu.utn.frba.dds.metaMapa.exception.exceptions;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoHashCode;

public class HechoAlreadyRequested extends RuntimeException {
    public HechoAlreadyRequested(HechoHashCode hechoHS) {
        super("¡Hecho con ID:" + hechoHS.getIdHecho() +
                " - " + hechoHS.getFuenteKey().getOrigen() + "ya ha sido solicitado para eliminar!");
    }

}
