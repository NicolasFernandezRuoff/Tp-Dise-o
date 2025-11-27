package ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors;

public class RecursoNoEnocontrado extends RuntimeException{
    private static final String MENSAJE_FORMATO = "%s con %s no encontrado";

    public RecursoNoEnocontrado(String recurso, Long id) {
        super(String.format(MENSAJE_FORMATO, recurso, id.toString()));
    }
}