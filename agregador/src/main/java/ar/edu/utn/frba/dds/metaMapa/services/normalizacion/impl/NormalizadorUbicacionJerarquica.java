package ar.edu.utn.frba.dds.metaMapa.services.normalizacion.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Localidad;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Municipio;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Pais;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Provincia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Ubicacion;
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
 * Normalizador para estandarizar las ubicaciones geográficas completas de los hechos.
 * Maneja la normalización de países, provincias, municipios y localidades con estructura completa.
 */
@Component
public class NormalizadorUbicacionCompleta implements INormalizadorHecho {
    
    private final Map<String, String> mapeosProvincias;
    private final Map<String, String> mapeosMunicipios;
    private final Map<String, String> mapeosPaises;
    private final Pattern patronCoordenadas;
    
    private final Map<String, Pais> cachePaises = new HashMap<>();
    private final Map<String, Provincia> cacheProvincias = new HashMap<>();
    private final Map<String, Municipio> cacheMunicipios = new HashMap<>();
    private final Map<String, Localidad> cacheLocalidades = new HashMap<>();
    
    @Autowired
    public NormalizadorUbicacionCompleta(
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
        
        Ubicacion ubicacionOriginal = hecho.getUbicacion();
        Ubicacion ubicacionNormalizada = normalizarUbicacion(ubicacionOriginal);
        
        if (!ubicacionesIguales(ubicacionOriginal, ubicacionNormalizada)) {
            return HechoNormalizationUtils.actualizarHechoConCambios(hecho, null, null, ubicacionNormalizada);
        }
        
        return hecho;
    }
    
    private Ubicacion normalizarUbicacion(Ubicacion ubicacion) {
        // Si ya tiene coordenadas válidas, mantenerlas y normalizar la jerarquía
        if (tieneCoordenadaValidas(ubicacion)) {
            return normalizarUbicacionConCoordenadas(ubicacion);
        }
        
        // Si no tiene coordenadas válidas, intentar normalizar por nombres
        return normalizarUbicacionPorNombres(ubicacion);
    }
    
    private boolean tieneCoordenadaValidas(Ubicacion ubicacion) {
        return ubicacion.getLatitud() != null && ubicacion.getLongitud() != null &&
               patronCoordenadas.matcher(ubicacion.getLatitud().trim()).matches() &&
               patronCoordenadas.matcher(ubicacion.getLongitud().trim()).matches();
    }
    
    private Ubicacion normalizarUbicacionConCoordenadas(Ubicacion ubicacion) {
        // Mantener las coordenadas existentes y normalizar la jerarquía geográfica
        Localidad localidadNormalizada = normalizarLocalidad(ubicacion.getLocalidad());
        
        Ubicacion nuevaUbicacion = new Ubicacion();
        nuevaUbicacion.setLatitud(ubicacion.getLatitud().trim());
        nuevaUbicacion.setLongitud(ubicacion.getLongitud().trim());
        nuevaUbicacion.setCalleAltura(ubicacion.getCalleAltura());
        nuevaUbicacion.setLocalidad(localidadNormalizada);
        
        return nuevaUbicacion;
    }
    
    private Ubicacion normalizarUbicacionPorNombres(Ubicacion ubicacion) {
        // Intentar extraer información geográfica de los campos disponibles
        String informacionUbicacion = extraerInformacionUbicacion(ubicacion);
        
        if (informacionUbicacion == null || informacionUbicacion.trim().isEmpty()) {
            return crearUbicacionPorDefecto();
        }
        
        // Normalizar la información extraída
        UbicacionParseada ubicacionParseada = parsearUbicacion(informacionUbicacion);
        
        // Crear nueva ubicación normalizada
        return crearUbicacionNormalizada(ubicacionParseada);
    }
    
    private String extraerInformacionUbicacion(Ubicacion ubicacion) {
        StringBuilder info = new StringBuilder();
        
        if (ubicacion.getCalleAltura() != null && !ubicacion.getCalleAltura().trim().isEmpty()) {
            info.append(ubicacion.getCalleAltura().trim()).append(" ");
        }
        
        if (ubicacion.getLatitud() != null && !patronCoordenadas.matcher(ubicacion.getLatitud().trim()).matches()) {
            info.append(ubicacion.getLatitud().trim()).append(" ");
        }
        
        if (ubicacion.getLongitud() != null && !patronCoordenadas.matcher(ubicacion.getLongitud().trim()).matches()) {
            info.append(ubicacion.getLongitud().trim()).append(" ");
        }
        
        if (ubicacion.getLocalidad() != null && ubicacion.getLocalidad().getNombre() != null) {
            info.append(ubicacion.getLocalidad().getNombre().trim()).append(" ");
        }
        
        return info.toString().trim();
    }
    
    private UbicacionParseada parsearUbicacion(String informacionUbicacion) {
        String infoNormalizada = normalizarTexto(informacionUbicacion);
        
        // Buscar país
        String paisNormalizado = buscarPais(infoNormalizada);
        
        // Buscar provincia
        String provinciaNormalizada = buscarProvincia(infoNormalizada);
        
        // Buscar municipio (requiere provincia)
        String municipioNormalizado = null;
        if (provinciaNormalizada != null) {
            municipioNormalizado = buscarMunicipio(infoNormalizada, provinciaNormalizada);
        }
        
        // Extraer localidad (el resto de la información)
        String localidadNormalizada = extraerLocalidad(infoNormalizada, provinciaNormalizada, municipioNormalizado);
        
        return new UbicacionParseada(paisNormalizado, provinciaNormalizada, municipioNormalizado, localidadNormalizada);
    }
    
    private String buscarPais(String informacion) {
        // Buscar coincidencia exacta primero
        for (Map.Entry<String, String> entry : mapeosPaises.entrySet()) {
            if (informacion.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        
        // Si no se encuentra, asumir Argentina por defecto (para provincias argentinas)
        return "Sin Pais";
    }
    
    private String buscarProvincia(String informacion) {
        // Buscar coincidencia exacta primero
        for (Map.Entry<String, String> entry : mapeosProvincias.entrySet()) {
            if (informacion.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        
        // Si no se encuentra, retornar "Sin Provincia"
        return "Sin Provincia";
    }
    
    private String buscarMunicipio(String informacion, String provincia) {
        String provinciaLimpia = normalizarTexto(provincia);
        
        for (Map.Entry<String, String> entry : mapeosMunicipios.entrySet()) {
            String clave = entry.getKey();
            if (clave.contains(provinciaLimpia) && informacion.contains(clave.substring(clave.lastIndexOf(".") + 1))) {
                return entry.getValue();
            }
        }
        
        return "Sin Municipio"; // Municipio por defecto
    }
    
    private String extraerLocalidad(String informacion, String provincia, String municipio) {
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
        
        return "Sin Localidad"; // Localidad por defecto
    }
    
    private Ubicacion crearUbicacionNormalizada(UbicacionParseada ubicacionParseada) {
        // Obtener o crear entidades jerarquicas
        Pais pais = obtenerPais(ubicacionParseada.pais);
        Provincia provincia = obtenerProvincia(ubicacionParseada.provincia, pais);
        Municipio municipio = obtenerMunicipio(ubicacionParseada.municipio, provincia);
        Localidad localidad = obtenerLocalidad(ubicacionParseada.localidad, municipio);
        
        Ubicacion nuevaUbicacion = new Ubicacion();
        nuevaUbicacion.setLatitud("Sin Coordenadas");
        nuevaUbicacion.setLongitud("Sin Coordenadas");
        nuevaUbicacion.setLocalidad(localidad);
        
        return nuevaUbicacion;
    }
    
    private Ubicacion crearUbicacionPorDefecto() {
        Pais argentina = obtenerPaisArgentina();
        Provincia buenosAires = obtenerProvincia("Buenos Aires", argentina);
        Municipio capital = obtenerMunicipio("Capital", buenosAires);
        Localidad centro = obtenerLocalidad("Centro", capital);
        
        Ubicacion ubicacionDefecto = new Ubicacion();
        ubicacionDefecto.setLatitud("Sin Coordenadas");
        ubicacionDefecto.setLongitud("Sin Coordenadas");
        ubicacionDefecto.setLocalidad(centro);
        
        return ubicacionDefecto;
    }
    
    private Localidad normalizarLocalidad(Localidad localidad) {
        if (localidad == null) {
            return obtenerLocalidad("Centro", obtenerMunicipio("Capital", obtenerProvincia("Buenos Aires", obtenerPaisArgentina())));
        }
        
        // Normalizar el municipio padre
        Municipio municipioNormalizado = normalizarMunicipio(localidad.getMunicipio());
        
        // Crear nueva localidad normalizada
        String nombreLocalidad = localidad.getNombre() != null ? 
            capitalizarPalabras(localidad.getNombre()) : "Centro";
        
        return obtenerLocalidad(nombreLocalidad, municipioNormalizado);
    }
    
    private Municipio normalizarMunicipio(Municipio municipio) {
        if (municipio == null) {
            return obtenerMunicipio("Capital", obtenerProvincia("Buenos Aires", obtenerPaisArgentina()));
        }
        
        // Normalizar la provincia padre
        Provincia provinciaNormalizada = normalizarProvincia(municipio.getProvincia());
        
        // Crear nuevo municipio normalizado
        String nombreMunicipio = municipio.getNombre() != null ? 
            capitalizarPalabras(municipio.getNombre()) : "Capital";
        
        return obtenerMunicipio(nombreMunicipio, provinciaNormalizada);
    }
    
    private Provincia normalizarProvincia(Provincia provincia) {
        if (provincia == null) {
            return obtenerProvincia("Buenos Aires", obtenerPaisArgentina());
        }
        
        // Normalizar el país padre
        Pais paisNormalizado = normalizarPais(provincia.getPais());
        
        // Crear nueva provincia normalizada
        String nombreProvincia = provincia.getNombre() != null ? 
            capitalizarPalabras(provincia.getNombre()) : "Buenos Aires";
        
        return obtenerProvincia(nombreProvincia, paisNormalizado);
    }
    
    private Pais normalizarPais(Pais pais) {
        if (pais == null) {
            return obtenerPaisArgentina();
        }
        
        String nombrePais = pais.getNombre() != null ? 
            capitalizarPalabras(pais.getNombre()) : "Argentina";
        
        return obtenerPais(nombrePais);
    }
    
    // Métodos para crear entidades sin persistencia
    private Pais obtenerPais(String nombre) {
        return cachePaises.computeIfAbsent(nombre, n -> {
            Pais pais = new Pais();
            pais.setNombre(n);
            return pais;
        });
    }
    
    private Provincia obtenerProvincia(String nombre, Pais pais) {
        String clave = pais.getNombre() + ":" + nombre;
        return cacheProvincias.computeIfAbsent(clave, c -> {
            Provincia provincia = new Provincia();
            provincia.setNombre(nombre);
            provincia.setPais(pais);
            return provincia;
        });
    }
    
    private Municipio obtenerMunicipio(String nombre, Provincia provincia) {
        String clave = provincia.getPais().getNombre() + ":" + provincia.getNombre() + ":" + nombre;
        return cacheMunicipios.computeIfAbsent(clave, c -> {
            Municipio municipio = new Municipio();
            municipio.setNombre(nombre);
            municipio.setProvincia(provincia);
            return municipio;
        });
    }
    
    private Localidad obtenerLocalidad(String nombre, Municipio municipio) {
        String clave = municipio.getProvincia().getPais().getNombre() + ":" + 
                      municipio.getProvincia().getNombre() + ":" + 
                      municipio.getNombre() + ":" + nombre;
        return cacheLocalidades.computeIfAbsent(clave, c -> {
            Localidad localidad = new Localidad();
            localidad.setNombre(nombre);
            localidad.setMunicipio(municipio);
            return localidad;
        });
    }
    
    
    private Pais obtenerPaisArgentina() {
        return obtenerPais("Argentina");
    }
    
    // Métodos de utilidad
    private String normalizarTexto(String texto) {
        if (texto == null) return "";
        
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")  // Remover acentos
                .toLowerCase()
                .replaceAll("[^a-z0-9\\s]", " ")  // Solo letras, números y espacios
                .replaceAll("\\s+", " ")  // Normalizar espacios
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
    
    private boolean ubicacionesIguales(Ubicacion ubi1, Ubicacion ubi2) {
        if (ubi1 == null && ubi2 == null) return true;
        if (ubi1 == null || ubi2 == null) return false;
        
        boolean coordenadasIguales = 
            (ubi1.getLatitud() == null ? ubi2.getLatitud() == null : ubi1.getLatitud().equals(ubi2.getLatitud())) &&
            (ubi1.getLongitud() == null ? ubi2.getLongitud() == null : ubi1.getLongitud().equals(ubi2.getLongitud()));
        
        boolean localidadesIguales = 
            (ubi1.getLocalidad() == null && ubi2.getLocalidad() == null) ||
            (ubi1.getLocalidad() != null && ubi2.getLocalidad() != null && 
             ubi1.getLocalidad().getNombre().equals(ubi2.getLocalidad().getNombre()));
        
        return coordenadasIguales && localidadesIguales;
    }
    
    // Clase interna para parsear ubicaciones
    private static class UbicacionParseada {
        final String pais;
        final String provincia;
        final String municipio;
        final String localidad;
        
        UbicacionParseada(String pais, String provincia, String municipio, String localidad) {
            this.pais = pais;
            this.provincia = provincia;
            this.municipio = municipio;
            this.localidad = localidad;
        }
    }
}
