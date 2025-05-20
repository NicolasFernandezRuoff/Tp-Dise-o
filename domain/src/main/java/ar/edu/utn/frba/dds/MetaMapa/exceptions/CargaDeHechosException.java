package exceptions;



public class CargaDeHechosException extends RuntimeException {
        public CargaDeHechosException(String mensaje, Throwable causa) {
            super(mensaje, causa);
        }
    
}
