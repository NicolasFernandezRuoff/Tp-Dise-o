package src.exceptions;

import org.springframework.boot.autoconfigure.SpringBootApplication;


public class CargaDeHechosException extends RuntimeException {
        public CargaDeHechosException(String mensaje, Throwable causa) {
            super(mensaje, causa);
        }
    
}
