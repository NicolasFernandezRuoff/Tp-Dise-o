package ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.exceptions;

public class ObjetoNoNuloException extends Exception {
    public ObjetoNoNuloException(int posicionObjeto, String nombreClase) {
        super("El objeto de la posición: '" + posicionObjeto + "' no puede " +
                        "ser nulo en el constructor de la clase: " + nombreClase);
    }
    
}
