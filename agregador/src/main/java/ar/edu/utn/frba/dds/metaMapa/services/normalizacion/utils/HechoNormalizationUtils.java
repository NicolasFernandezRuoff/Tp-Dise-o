package ar.edu.utn.frba.dds.metaMapa.services.normalizacion.utils;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Ubicacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.UbicacionCompleta;

import java.time.LocalDateTime;

/**
 * Utilidades para normalización eficiente de hechos.
 * Evita crear nuevos objetos innecesariamente.
 */
public class HechoNormalizationUtils {


    public static Hecho actualizarSiNecesario(Hecho hechoOriginal,
                                              Categoria nuevaCategoria,
                                              Ubicacion nuevaUbicacion,
                                              LocalDateTime nuevaFechaAcontecimiento,
                                              LocalDateTime nuevaFechaAlta,
                                              LocalDateTime nuevoUpdateAt) {
        
        boolean necesitaCambio = false;
        
        // Verificar si algún campo inmutable cambió
        if (!objetosIguales(hechoOriginal.getCategoria(), nuevaCategoria)) {
            necesitaCambio = true;
        }
        if (!objetosIguales(hechoOriginal.getUbicacion(), nuevaUbicacion)) {
            necesitaCambio = true;
        }
        if (!objetosIguales(hechoOriginal.getFechaAcontecimiento(), nuevaFechaAcontecimiento)) {
            necesitaCambio = true;
        }
        if (!objetosIguales(hechoOriginal.getFechaAlta(), nuevaFechaAlta)) {
            necesitaCambio = true;
        }
        
        // Si no hay cambios en campos inmutables, solo actualizar campos mutables
        if (!necesitaCambio) {
            // Solo actualizar updateAt si cambió (es mutable)
            if (!objetosIguales(hechoOriginal.getUpdateAt(), nuevoUpdateAt)) {
                hechoOriginal.setUpdateAt(nuevoUpdateAt);
            }
            return hechoOriginal; // Devolver el mismo objeto, sin crear uno nuevo
        }
        /*
        // Si hay cambios, crear nuevo objeto solo con los campos que cambiaron
        return Hecho.builder()
                .id(hechoOriginal.getId())
                .fuente(hechoOriginal.getIdFuente())
                .idPorFuente(hechoOriginal.getIdHechoPorFuente())
                .titulo(hechoOriginal.getTitulo())
                .descripcion(hechoOriginal.getDescripcion())
                .categoria(nuevaCategoria != null ? nuevaCategoria : hechoOriginal.getCategoria())
                .ubicacion(nuevaUbicacion != null ? nuevaUbicacion : hechoOriginal.getUbicacion())
                .fechaAcontecimiento(nuevaFechaAcontecimiento != null ? nuevaFechaAcontecimiento : hechoOriginal.getFechaAcontecimiento())
                .fechaAlta(nuevaFechaAlta != null ? nuevaFechaAlta : hechoOriginal.getFechaAlta())
                .origen(hechoOriginal.getOrigen())
                .etiquetas(hechoOriginal.getEtiquetas())
                .multimedia(hechoOriginal.getMultimedia())
                .idContribuyente(hechoOriginal.getIdContribuyente())
                .eliminado(hechoOriginal.isEliminado())
                .updateAt(nuevoUpdateAt != null ? nuevoUpdateAt : hechoOriginal.getUpdateAt())
                .build();

         */
        return null;
    }

    /**
     * Compara dos objetos de manera segura (null-safe).
     */
    private static boolean objetosIguales(Object obj1, Object obj2) {
        if (obj1 == null && obj2 == null) return true;
        if (obj1 == null || obj2 == null) return false;
        
        // Comparación especial para Categoria
        if (obj1 instanceof Categoria cat1 && obj2 instanceof Categoria cat2) {
            return cat1.getDescripcion().equals(cat2.getDescripcion());
        }
        
        // Comparación especial para Ubicacion
        if (obj1 instanceof Ubicacion ubi1 && obj2 instanceof Ubicacion ubi2) {
            return ubi1.getLatitud().equals(ubi2.getLatitud()) && 
                   ubi1.getLongitud().equals(ubi2.getLongitud());
        }
        
        // Comparación especial para UbicacionCompleta
        if (obj1 instanceof UbicacionCompleta ubi1 && obj2 instanceof UbicacionCompleta ubi2) {
            return campoIgual(ubi1.getLatitud(), ubi2.getLatitud()) && 
                   campoIgual(ubi1.getLongitud(), ubi2.getLongitud()) &&
                   campoIgual(ubi1.getPais(), ubi2.getPais()) &&
                   campoIgual(ubi1.getProvincia(), ubi2.getProvincia()) &&
                   campoIgual(ubi1.getMunicipio(), ubi2.getMunicipio()) &&
                   campoIgual(ubi1.getLocalidad(), ubi2.getLocalidad());
        }
        
        return obj1.equals(obj2);
    }
    
    /**
     * Compara dos campos de manera null-safe.
     */
    private static boolean campoIgual(String campo1, String campo2) {
        if (campo1 == null && campo2 == null) return true;
        if (campo1 == null || campo2 == null) return false;
        return campo1.equals(campo2);
    }

    /**
     * Actualiza un hecho con nuevos valores solo si realmente han cambiado.
     * Si no hay cambios, devuelve el objeto original para optimizar memoria.
     */
    public static Hecho actualizarHechoConCambios(Hecho original, 
                                                  String nuevaDescripcion,
                                                  Categoria nuevaCategoria,
                                                  Ubicacion nuevaUbicacion) {
        
        boolean necesitaCambio = false;
        
        if (nuevaDescripcion != null && !nuevaDescripcion.equals(original.getDescripcion())) {
            necesitaCambio = true;
        }
        if (nuevaCategoria != null && !objetosIguales(original.getCategoria(), nuevaCategoria)) {
            necesitaCambio = true;
        }
        if (nuevaUbicacion != null && !objetosIguales(original.getUbicacion(), nuevaUbicacion)) {
            necesitaCambio = true;
        }
        
        if (!necesitaCambio) {
            return original; // No crear objeto nuevo si no es necesario
        }
        return null;
        /*
        return Hecho.builder()
                .id(original.getId())
                .idFuente(original.getIdFuente())
                .idHechoPorFuente(original.getIdHechoPorFuente())
                .titulo(original.getTitulo())
                .descripcion(nuevaDescripcion != null ? nuevaDescripcion : original.getDescripcion())
                .categoria(nuevaCategoria != null ? nuevaCategoria : original.getCategoria())
                .ubicacion(nuevaUbicacion != null ? nuevaUbicacion : original.getUbicacion())
                .fechaAcontecimiento(original.getFechaAcontecimiento())
                .fechaAlta(original.getFechaAlta())
                .origen(original.getOrigen())
                .etiquetas(original.getEtiquetas())
                .multimedia(original.getMultimedia())
                .idContribuyente(original.getIdContribuyente())
                .eliminado(original.isEliminado())
                .updateAt(original.getUpdateAt())
                .build();

         */
    }
}
