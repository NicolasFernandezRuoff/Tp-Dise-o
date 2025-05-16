package src.exceptions;

import org.springframework.boot.autoconfigure.SpringBootApplication;


public class ArchivoInvalidoException extends Exception {
        public ArchivoInvalidoException(String mensaje) {
            super(mensaje);
        }
}
