# Sistema de Normalización de Hechos

## Descripción

El sistema de normalización de hechos es una funcionalidad que permite estandarizar la información de los hechos antes de su persistencia en la base de datos. Este sistema resuelve las inconsistencias que surgen al integrar servicios externos con diferentes convenciones de nomenclatura.

## Componentes

### 1. Interfaz INormalizadorHecho

Define el contrato básico simplificado que deben cumplir todos los normalizadores:

```java
public interface INormalizadorHecho {
    /**
     * Normaliza un hecho aplicando las reglas de estandarización correspondientes.
     * Si el normalizador no puede o no necesita procesar el hecho, devuelve el mismo objeto.
     */
    Hecho normalizar(Hecho hecho);
}
```

**DISEÑO SIMPLIFICADO**: 
- ✅ Sin método `puedeNormalizar()` - cada normalizador decide internamente
- ✅ Sin prioridades - los normalizadores son completamente independientes
- ✅ Lógica más directa - si no puede procesar, devuelve el mismo objeto

### 2. Normalizadores Implementados

#### NormalizadorCategoria
- **Función**: Estandariza nombres de categorías
- **Principio**: Solo cambia formato, respeta el contenido original
- **Ejemplos**:
  - "incendio forestal" → "Incendio Forestal"
  - "fuego forestal" → "Incendio Forestal"
  - "accidente de transito" → "Accidente de Tránsito"

#### NormalizadorUbicacion
- **Función**: Normaliza coordenadas y mapea nombres de lugares
- **Principio**: Convierte nombres a coordenadas, valida formato
- **Ejemplos**:
  - "CABA" → "-34.603722, -58.381592"
  - "córdoba" → "-31.420083, -64.188776"
  - Valida rangos de coordenadas (lat: -90 a 90, lng: -180 a 180)

#### NormalizadorFecha
- **Función**: Normaliza formato de fechas y valida coherencia
- **Principio**: RESPETA fechas originales, solo estandariza formato
- **Validaciones**:
  - Solo normaliza segundos y nanosegundos a 0
  - Valida coherencia (emite advertencias, NO modifica)
  - Valida rangos (1800 - presente + 10 años, permite eventos futuros)
  - **IMPORTANTE**: No cambia fechas arbitrariamente

### 3. Integración Directa

La normalización se integra directamente en `HechoService` sin necesidad de un servicio separado:

```java
@Service
public class HechoService {
    private final List<INormalizadorHecho> normalizadores;
    
    public Mono<HechoDTO> saveHecho(HechoDTO hechoDTO) {
        Hecho hechoNuevo = HechoMapper.toDomain(hechoDTO);
        Hecho hechoNormalizado = normalizarHecho(hechoNuevo); // Normalización directa
        return hechoRepository.saveHecho(hechoNormalizado).map(HechoMapper::toDTO);
    }
    
    private Hecho normalizarHecho(Hecho hecho) {
        // Aplicar todos los normalizadores directamente
        for (INormalizadorHecho normalizador : normalizadores) {
            hecho = normalizador.normalizar(hecho);
        }
        return hecho;
    }
}
```

**Diseño simplificado**:
- ✅ **Sin servicio intermedio**: La lógica está donde se necesita
- ✅ **Menos capas**: Más directo y fácil de entender
- ✅ **Optimización de memoria**: Solo crea nuevos objetos cuando es necesario
- ✅ **Respeto por datos originales**: No modifica arbitrariamente la información

## Configuración

### Archivos de Mapeo

#### mapeo-categorias.properties
```properties
categoria.incendio.forestal=Incendio Forestal
categoria.fuego.forestal=Incendio Forestal
categoria.inundacion=Inundación
# ... más mapeos
```

#### mapeo-ubicaciones.properties
```properties
ubicacion.caba=-34.603722,-58.381592
ubicacion.cordoba=-31.420083,-64.188776
ubicacion.rosario=-32.944690,-60.650540
# ... más mapeos
```

## Integración

### En el Flujo de Guardado

El sistema se integra automáticamente en `HechoService.saveHecho()`:

```java
@Override
public Mono<HechoDTO> saveHecho(HechoDTO hechoDTO) {
    Hecho hechoNuevo = HechoMapper.toDomain(hechoDTO);
    
    // Aplicar normalización antes de guardar
    Hecho hechoNormalizado = normalizarHecho(hechoNuevo);
    
    return hechoRepository.saveHecho(hechoNormalizado)
            .map(HechoMapper::toDTO);
}
```

**Ventajas de la integración directa**:
- ✅ **Menos dependencias**: No necesita servicios adicionales
- ✅ **Más eficiente**: Sin capas intermedias
- ✅ **Más simple**: La lógica está donde se usa

## Uso

### Normalización Automática

La normalización se aplica automáticamente cuando se guarda un hecho a través de `HechoService.saveHecho()`:

```java
// El hecho se normaliza automáticamente antes de guardarse
HechoDTO hechoDTO = new HechoDTO(...);
Mono<HechoDTO> resultado = hechoService.saveHecho(hechoDTO);
```

### Verificar si Necesita Normalización

```java
boolean necesitaNormalizacion = hechoService.necesitaNormalizacion(hechoDTO);
```

## Casos de Uso

### 1. Normalización de Categorías
```
Entrada: "fuego forestal"
Salida: "Incendio Forestal"
```

### 2. Normalización de Ubicaciones
```
Entrada: latitud="CABA", longitud="Argentina"
Salida: latitud="-34.603722", longitud="-58.381592"
```

### 3. Validación de Fechas
```
Entrada: fechaAcontecimiento="2025-12-31", fechaAlta="2024-01-01"
Salida: fechaAcontecimiento="2024-01-01" (ajustada por coherencia)
```

## Extensibilidad

### Agregar Nuevos Normalizadores

1. Implementar la interfaz `INormalizadorHecho`
2. Anotar con `@Component`
3. El sistema los detectará automáticamente

```java
@Component
public class MiNuevoNormalizador implements INormalizadorHecho {
    @Override
    public Hecho normalizar(Hecho hecho) {
        // Si no puede procesar el hecho, devolver tal como está
        if (hecho == null || !puedeProcesar(hecho)) {
            return hecho;
        }
        
        // Aplicar lógica de normalización
        // ...
        
        // Devolver hecho modificado o el mismo si no cambió nada
        return hechoNormalizado;
    }
    
    private boolean puedeProcesar(Hecho hecho) {
        // Lógica interna para determinar si puede procesar
        return true;
    }
}
```

**Ventajas del diseño simplificado**:
- ✅ Menos código boilerplate
- ✅ Más fácil de entender y mantener
- ✅ Cada normalizador es autónomo
- ✅ No hay dependencias entre normalizadores

### Actualizar Mapeos

Los archivos de configuración pueden modificarse sin recompilar:
- `mapeo-categorias.properties`
- `mapeo-ubicaciones.properties`

## Consideraciones de Rendimiento

- **Optimización de memoria**: Solo crea nuevos objetos cuando realmente hay cambios
- **Ejecución eficiente**: Los normalizadores son independientes, no requieren orden específico
- **Validación previa**: Cada normalizador valida si puede procesar el hecho antes de aplicar cambios
- **Mapeos en memoria**: Los mapeos se cargan una vez al inicio de la aplicación
- **Idempotencia**: Normalizar un hecho ya normalizado no lo modifica
- **Respeto por datos**: No se alteran arbitrariamente fechas u otros valores originales

## Logs y Monitoreo

El sistema registra:
- Errores durante la normalización
- Estadísticas de aplicación por normalizador
- Tiempo de procesamiento
- Hechos que requieren normalización

## Mantenimiento

### Actualizar Mapeos de Categorías
1. Editar `mapeo-categorias.properties`
2. Reiniciar la aplicación
3. Verificar con endpoint `/normalizadores`

### Actualizar Mapeos de Ubicaciones
1. Editar `mapeo-ubicaciones.properties`
2. Reiniciar la aplicación
3. Probar con endpoint `/normalizar/ubicacion`
