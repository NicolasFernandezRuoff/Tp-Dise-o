package ar.edu.utn.frba.dds.metaMapa.services.normalizacion;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;

/**
 * Interfaz para definir el contrato de normalización de hechos.
 * Permite aplicar diferentes estrategias de normalización sobre los hechos
 * antes de su persistencia en la base de datos.
 */
public interface INormalizadorHecho {
    
    /**
     * Normaliza un hecho aplicando las reglas de estandarización correspondientes.
     * Si el normalizador no puede o no necesita procesar el hecho, devuelve el mismo objeto.
     */
    Hecho normalizar(Hecho hecho);
}
