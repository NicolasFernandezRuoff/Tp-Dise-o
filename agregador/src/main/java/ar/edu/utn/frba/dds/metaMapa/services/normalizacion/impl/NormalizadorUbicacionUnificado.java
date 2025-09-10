package ar.edu.utn.frba.dds.metaMapa.services.normalizacion.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.UbicacionCompleta;
import ar.edu.utn.frba.dds.metaMapa.services.normalizacion.INormalizadorHecho;
import ar.edu.utn.frba.dds.metaMapa.services.normalizacion.utils.HechoNormalizationUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Normalizador unificado que procesa todos los aspectos geográficos
 * en una estructura completa (sin jerarquías de objetos).
 */
@Component
public class NormalizadorUbicacionUnificado implements INormalizadorHecho {
    
    private final Map<String, String> mapeosProvincias;
    private final Map<String, String> mapeosMunicipios;
    private final Map<String, String> mapeosPaises;
    private final Pattern patronCoordenadas;
    
    @Autowired
    public NormalizadorUbicacionUnificado(
            @Qualifier("mapeosProvinciasConfig") Map<String, String> mapeosProvincias,
            @Qualifier("mapeosMunicipiosConfig") Map<String, String> mapeosMunicipios,
            @Qualifier("mapeosPaisesConfig") Map<String, String> mapeosPaises) {
        this.mapeosProvincias = new HashMap<>(mapeosProvincias);
        this.mapeosMunicipios = new HashMap<>(mapeosMunicipios);
        this.mapeosPaises = new HashMap<>(mapeosPaises);
        this.patronCoordenadas = Pattern.compile("^-?\\d+\\.\\d+$");
    }
    
    @Override
    public Hecho normalizar(Hecho hecho) {
        if (hecho == null || hecho.getUbicacion() == null) {
            return hecho;
        }
        
        // Convertir ubicación jerárquica a completa y normalizar
        UbicacionCompleta ubicacionCompleta = convertirYNormalizar(hecho.getUbicacion());
        
        // Crear nuevo hecho con ubicación completa normalizada
        return HechoNormalizationUtils.actualizarHechoConCambios(hecho, null, null, ubicacionCompleta);
    }
    
    private UbicacionCompleta convertirYNormalizar(Object ubicacionOriginal) {
        // Extraer información de la ubicación original (jerárquica o ya completa)
        InformacionUbicacion info = extraerInformacion(ubicacionOriginal);
        
        // Normalizar coordenadas
        String[] coordenadasNormalizadas = normalizarCoordenadas(info.latitud, info.longitud);
        String latitudNormalizada = coordenadasNormalizadas != null ? coordenadasNormalizadas[0] : "Sin Coordenadas";
        String longitudNormalizada = coordenadasNormalizadas != null ? coordenadasNormalizadas[1] : "Sin Coordenadas";
        
        // Normalizar campos geográficos
        String paisNormalizado = normalizarPais(info.informacionTexto);
        String provinciaNormalizada = normalizarProvincia(info.informacionTexto);
        String municipioNormalizado = normalizarMunicipio(info.informacionTexto, provinciaNormalizada);
        String localidadNormalizada = normalizarLocalidad(info.informacionTexto, provinciaNormalizada, municipioNormalizado);
        
        return new UbicacionCompleta(
            latitudNormalizada,
            longitudNormalizada,
            info.calleAltura,
            localidadNormalizada,
            municipioNormalizado,
            provinciaNormalizada,
            paisNormalizado
        );
    }
    
    private InformacionUbicacion extraerInformacion(Object ubicacion) {
        // Aquí extraes la información de la ubicación original
        // Ya sea jerárquica (con objetos anidados) o plana
        
        InformacionUbicacion info = new InformacionUbicacion();
        
        // Usar reflection o casting para extraer campos
        if (ubicacion instanceof ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Ubicacion ubicacionJerarquica) {
            info.latitud = ubicacionJerarquica.getLatitud();
            info.longitud = ubicacionJerarquica.getLongitud();
            info.calleAltura = ubicacionJerarquica.getCalleAltura();
            
            // Construir texto para parsing desde la jerarquía
            StringBuilder textoCompleto = new StringBuilder();
            if (info.calleAltura != null) textoCompleto.append(info.calleAltura).append(" ");
            if (info.latitud != null && !patronCoordenadas.matcher(info.latitud.trim()).matches()) {
                textoCompleto.append(info.latitud).append(" ");
            }
            if (info.longitud != null && !patronCoordenadas.matcher(info.longitud.trim()).matches()) {
                textoCompleto.append(info.longitud).append(" ");
            }
            
            // Extraer de la localidad jerárquica si existe
            if (ubicacionJerarquica.getLocalidad() != null) {
                var localidad = ubicacionJerarquica.getLocalidad();
                if (localidad.getNombre() != null) textoCompleto.append(localidad.getNombre()).append(" ");
                
                if (localidad.getMunicipio() != null) {
                    var municipio = localidad.getMunicipio();
                    if (municipio.getNombre() != null) textoCompleto.append(municipio.getNombre()).append(" ");
                    
                    if (municipio.getProvincia() != null) {
                        var provincia = municipio.getProvincia();
                        if (provincia.getNombre() != null) textoCompleto.append(provincia.getNombre()).append(" ");
                        
                        if (provincia.getPais() != null && provincia.getPais().getNombre() != null) {
                            textoCompleto.append(provincia.getPais().getNombre()).append(" ");
                        }
                    }
                }
            }
            
            info.informacionTexto = textoCompleto.toString().trim();
        }
        
        return info;
    }
    
    private String[] normalizarCoordenadas(String latitud, String longitud) {
        String latitudNormalizada = normalizarCoordenada(latitud, true);
        String longitudNormalizada = normalizarCoordenada(longitud, false);
        
        if (latitudNormalizada != null && longitudNormalizada != null) {
            return new String[]{latitudNormalizada, longitudNormalizada};
        }
        
        return null;
    }
    
    private String normalizarCoordenada(String coordenada, boolean esLatitud) {
        if (coordenada == null || coordenada.trim().isEmpty()) {
            return null;
        }
        
        // Limpiar la coordenada
        String coordenadaLimpia = coordenada.trim()
                .replace(",", ".")
                .replace("°", "")
                .replace("'", "")
                .replace("\"", "")
                .replaceAll("[^-0-9.]", "");
        
        try {
            double valor = Double.parseDouble(coordenadaLimpia);
            
            // Validar rangos
            if (esLatitud) {
                if (valor >= -90 && valor <= 90) {
                    return String.format("%.6f", valor);
                }
            } else {
                if (valor >= -180 && valor <= 180) {
                    return String.format("%.6f", valor);
                }
            }
        } catch (NumberFormatException e) {
            // No es un número válido
        }
        
        return null;
    }
    
    private String normalizarPais(String informacion) {
        String infoNormalizada = normalizarTexto(informacion);
        
        for (Map.Entry<String, String> entry : mapeosPaises.entrySet()) {
            if (infoNormalizada.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        
        return "Argentina"; // Por defecto
    }
    
    private String normalizarProvincia(String informacion) {
        String infoNormalizada = normalizarTexto(informacion);
        
        for (Map.Entry<String, String> entry : mapeosProvincias.entrySet()) {
            if (infoNormalizada.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        
        return "Buenos Aires"; // Por defecto
    }
    
    private String normalizarMunicipio(String informacion, String provincia) {
        String infoNormalizada = normalizarTexto(informacion);
        String provinciaLimpia = normalizarTexto(provincia);
        
        for (Map.Entry<String, String> entry : mapeosMunicipios.entrySet()) {
            String clave = entry.getKey();
            if (clave.contains(provinciaLimpia) && infoNormalizada.contains(clave.substring(clave.lastIndexOf(".") + 1))) {
                return entry.getValue();
            }
        }
        
        return "Capital"; // Por defecto
    }
    
    private String normalizarLocalidad(String informacion, String provincia, String municipio) {
        String resultado = informacion;
        
        // Remover provincia y municipio de la información
        if (provincia != null) {
            resultado = resultado.replace(normalizarTexto(provincia), "").trim();
        }
        if (municipio != null) {
            resultado = resultado.replace(normalizarTexto(municipio), "").trim();
        }
        
        // Si queda información útil, usarla como localidad
        if (resultado.length() > 2) {
            return capitalizarPalabras(resultado);
        }
        
        return "Centro"; // Por defecto
    }
    
    private String normalizarTexto(String texto) {
        if (texto == null) return "";
        
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase()
                .replaceAll("[^a-z0-9\\s]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }
    
    private String capitalizarPalabras(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return texto;
        }
        
        String[] palabras = texto.toLowerCase().split("\\s+");
        StringBuilder resultado = new StringBuilder();
        
        for (int i = 0; i < palabras.length; i++) {
            if (i > 0) {
                resultado.append(" ");
            }
            if (palabras[i].length() > 0) {
                resultado.append(Character.toUpperCase(palabras[i].charAt(0)))
                         .append(palabras[i].substring(1));
            }
        }
        
        return resultado.toString();
    }
    
    // Clase interna para manejar información extraída
    private static class InformacionUbicacion {
        String latitud;
        String longitud;
        String calleAltura;
        String informacionTexto = "";
    }
}
