package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso;

public class AlgoritmoConsensoFactory {
    public static IAlgoritmoConsenso getAlgoritmoFromEnum(AlgoritmoConsenso algoritmoConsenso) {
        return switch (algoritmoConsenso) {
            case MULTIPLES_MENCIONES -> new MultiplesMenciones();
            case MAYORIA_SIMPLE -> new MayoriaSimple();
            case CONSENSO_ABSOLUTO -> new ConsensoAbsoluto();
            case SIN_CONSENSO -> new SinConsenso();
        };
    }

    public static IAlgoritmoConsenso getAlgoritmoFromString(String nombreAlgoritmo) {
        try {
            AlgoritmoConsenso algoritmoEnum = AlgoritmoConsenso.valueOf(nombreAlgoritmo);
            return getAlgoritmoFromEnum(algoritmoEnum);
        } catch (IllegalArgumentException e) {
            return null; 
        }
    }

}
