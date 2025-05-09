package ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.validadores;

import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.exceptions.ArchivoInvalidoException;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.exceptions.ObjetoNoNuloException;

public class Validador {


    // Cada vez que se use el validador habria que usar un try-catch para manejar la excepcion
    public static void esArchivoCsv(String archivo) throws ArchivoInvalidoException {
        if (archivo == null || !archivo.toLowerCase().endsWith(".csv")) {
            throw new ArchivoInvalidoException("El archivo debe tener extensión .csv");
        }
    }

    // El Template es para que se pueda pasar cualquier clase y que sea mucho mas expresivo el mensaje de Exception
    // Cada vez que se use el validador habria que usar un try-catch para manejar la excepcion
    public static <T> void esNoNulo(Class<T> clase, Object ... objs) throws ObjetoNoNuloException {
        for (int i = 0; i < objs.length; i++) {
            if (objs[i] == null) {
                throw new ObjetoNoNuloException(i + 1, clase.getSimpleName());
            }
        }
    }



}
