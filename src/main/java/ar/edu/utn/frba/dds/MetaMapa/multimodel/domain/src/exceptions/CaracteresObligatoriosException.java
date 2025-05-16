package src.exceptions;

import org.springframework.boot.autoconfigure.SpringBootApplication;


public class CaracteresObligatoriosException extends Exception {
        public CaracteresObligatoriosException(String campo, int cantidad) {
            super("El campo " + campo + " debe tener al menos " + cantidad + " caracteres.");
        }
    
}
