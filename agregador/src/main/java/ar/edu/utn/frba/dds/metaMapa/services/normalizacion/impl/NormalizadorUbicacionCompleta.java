/*
package ar.edu.utn.frba.dds.metaMapa.services.normalizacion.impl;
 */

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.services.normalizacion.INormalizadorHecho;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Normalizador completo que utiliza todos los normalizadores individuales
 * para normalizar todos los aspectos de ubicación de manera integral.
 * 
 * Este normalizador aplica en secuencia:
 * 1. NormalizadorCoordenadas
 * 2. NormalizadorPais  
 * 3. NormalizadorProvincia
 * 4. NormalizadorMunicipio
 * 5. NormalizadorLocalidad
 */
/*
@Component
public class NormalizadorUbicacionCompleta implements INormalizadorHecho {
    
    private final NormalizadorCoordenadas normalizadorCoordenadas;
    private final NormalizadorPais normalizadorPais;
    private final NormalizadorProvincia normalizadorProvincia;
    private final NormalizadorMunicipio normalizadorMunicipio;
    private final NormalizadorLocalidad normalizadorLocalidad;
    
    @Autowired
    public NormalizadorUbicacionCompleta(
            NormalizadorCoordenadas normalizadorCoordenadas,
            NormalizadorPais normalizadorPais,
            NormalizadorProvincia normalizadorProvincia,
            NormalizadorMunicipio normalizadorMunicipio,
            NormalizadorLocalidad normalizadorLocalidad) {
        
        this.normalizadorCoordenadas = normalizadorCoordenadas;
        this.normalizadorPais = normalizadorPais;
        this.normalizadorProvincia = normalizadorProvincia;
        this.normalizadorMunicipio = normalizadorMunicipio;
        this.normalizadorLocalidad = normalizadorLocalidad;
    }
    
    @Override
    public Hecho normalizar(Hecho hecho) {
        if (hecho == null || hecho.getUbicacion() == null) {
            return hecho;
        }
        
        // Aplicar cada normalizador en secuencia
        // Cada uno trabaja sobre el resultado del anterior
        
        // 1. Normalizar coordenadas
        Hecho hechoConCoordenadas = normalizadorCoordenadas.normalizar(hecho);
        
        // 2. Normalizar país
        Hecho hechoConPais = normalizadorPais.normalizar(hechoConCoordenadas);
        
        // 3. Normalizar provincia  
        Hecho hechoConProvincia = normalizadorProvincia.normalizar(hechoConPais);
        
        // 4. Normalizar municipio
        Hecho hechoConMunicipio = normalizadorMunicipio.normalizar(hechoConProvincia);
        
        // 5. Normalizar localidad
        Hecho hechoFinal = normalizadorLocalidad.normalizar(hechoConMunicipio);
        
        return hechoFinal;
    }
}*/