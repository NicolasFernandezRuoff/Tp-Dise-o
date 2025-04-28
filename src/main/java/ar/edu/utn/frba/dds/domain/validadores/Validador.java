package ar.edu.utn.frba.dds.domain.validadores;

public class Validador {

    public static void esArchivoCsv(String archivo) {
        if (archivo == null || !archivo.toLowerCase().endsWith(".csv")) {
            throw new IllegalArgumentException("El archivo debe tener extensión .csv");
        }
    }

    // El Template es para que se pueda pasar cualquier clase y que sea mucho mas expresivo el mensaje de Exception
    public static <T> void esNoNulo(Class<T> clase, Object ... objs) {
        for (int i = 0; i < objs.length; i++) {
            if (objs[i] == null) {
                throw new IllegalArgumentException("El objeto de la posición: '" + (i + 1) + "' no puede " +
                        "ser nulo en el constructor de la clase: " + clase.getSimpleName());
            }
        }
    }



}
