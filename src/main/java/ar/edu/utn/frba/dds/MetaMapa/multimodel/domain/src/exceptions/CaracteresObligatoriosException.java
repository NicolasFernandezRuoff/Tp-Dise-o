package ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.exceptions;

public class CaracteresObligatoriosException extends Exception {
        public CaracteresObligatoriosException(String campo, int cantidad) {
            super("El campo " + campo + " debe tener al menos " + cantidad + " caracteres.");
        }
    
}
