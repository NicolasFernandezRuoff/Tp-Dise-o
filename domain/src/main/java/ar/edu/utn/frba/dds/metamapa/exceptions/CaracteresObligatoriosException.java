package ar.edu.utn.frba.dds.metamapa.exceptions;



public class CaracteresObligatoriosException extends Exception {
        public CaracteresObligatoriosException(String campo, int cantidad) {
            super("El campo " + campo + " debe tener al menos " + cantidad + " caracteres.");
        }
    
}
