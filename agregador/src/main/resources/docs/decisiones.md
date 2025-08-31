# Decisiones de Diseño  🚀 

## <span style="color:#6f7ede">Implementación de Adapters en dominio</span>

---
* **Estado**: **Aceptada**
* **Fecha**:
* **Participantes**: [Mati y Leo]

### Contexto:
Se refactorizó el código en la entrega 2 ya que los adapters estaban en la capa service, generando mucho acoplamiento y poca extensibilidad. RefrescoService tendría múltiples clientes inyectados para distintos servicios. Al mover los adapters al dominio:

* Se almacena únicamente la URI en instancias de la clase `Fuente`.
* Se evita depender de clientes externos.
* El sistema solo llama a las fuentes con `.getHechos()`.

### Opcion 1 (elegida)
Que cada fuente tenga su uri y su adapter.

* Pros:
  * Menor acoplamiento.
  * Mayor extensibilidad.
* Contras:
  * Ninguno relevante.

### Opcion 2 (no elegida)
* Pros:
  * Fácil de implementar
* Contras:
  * Mucho acoplamiento.
  * No es extensible.

---

## <span style="color:#6f7ede">Modelado de Etiqueta y Categoría como clases</span>

---
* **Estado**: **Aceptada**
* **Fecha**:
* **Participantes**: [Mati y Leo]

### Contexto:
Clases como `Etiqueta` o `Categoría` se modelan como clases y no como atributos tipo `String` en `Hecho` para:

* Mantener consistencia y mantenibilidad del sistema.
* Permitir desplegables en el front con referencias únicas.

Si se hubiese usado `String`, distintos usuarios podrían escribir “Incendio” e “incendio”, generando inconsistencias.

### Opcion 1 (elegida)
Modelarlas como clases.

* Pros:
  * Mantiene consistencia.
  * Facilita el front-end.
  * Mantenible
* Contras:
  * Complejidad de clase adicional, que es mínima.

### Opcion 2 (no eleigda)
Modelarlas como atributos tipo String en la clase que los contiene.
* Pros:
  * Simple.
  
* Contras:
  * Distintos usuarios podrían escribir “Incendio” e “incendio”, generando inconsistencias.
  * No mantenible

---

## <span style="color:#6f7ede">Uso del Patrón Criteria</span>

---
* **Estado**: **Aceptada**
* **Fecha**:
* **Participantes**: [Mati y Leo]

### Contexto:
Se implementó el patrón `Criteria` para poder construir criterios con combinaciones de `OR`, `AND` y `NOT` sobre los hechos.

### Opcion 1 (elegida)
Patrón Criteria

* Pros:
  * Flexibilidad para construir filtros complejos.
  * Código más limpio y extensible.
* Contras:
  * Ninguno relevante.

### Opcion 2 (no elegida pero no está mal)

* Pros:
  * Simple
* Contras
  * No permite combinaciones para disyunciones o negaciones.

---

## <span style="color:#6f7ede">Uso del Patrón Strategy en algoritmos de consenso</span>

---
* **Estado**: **Aceptada**
* **Fecha**:
* **Participantes**: [Mati y Leo]

### Contexto:
Se implementa `Strategy` para los algoritmos de consenso porque son distintas formas de resolver un mismo problema y pueden cambiar en tiempo de ejecución tras la elección de un administrador.

### Opciones consideradas

* Única opción: Patrón `Strategy`.
* Pros:
  * Permite cambiar algoritmos en tiempo de ejecución.
  * Facilita extensión a nuevos algoritmos.
* Contras:
  * Ninguno relevante.

---

## <span style="color:#6f7ede">CronTask en ConsensoScheduler a las 2 AM</span>

---
* **Estado**: **Aceptada**
* **Fecha**:
* **Participantes**: [Mati y Leo]

### Contexto:
Las tareas de consenso son muy pesadas, por lo que se programan a las 2 AM, cuando el tráfico de usuarios es mínimo.

### Opciones consideradas

* Única opción: horario de baja carga.
* Pros:
  * No afecta experiencia de usuarios.
* Contras:
  * Ninguno relevante.

---

## <span style="color:#6f7ede">CronTask en RefrescoScheduler cada 1 hora PULL-BASED</span>

---
* **Estado**: **Aceptada**
* **Fecha**:
* **Participantes**: [Mati y Leo]

### Contexto:
Se refrescan los hechos modificados desde la última actualización de cada fuente cada hora para mantener datos actualizados a
través de un mecanismo pull-based

### Opciones consideradas

* Única opción: refresco horario.
* Pros:
  * Mantiene datos consistentes.
* Contras:
  * Ninguno relevante.

---

## <span style="color:#6f7ede">Mecanismo Push-based para notificación de nuevos hechos</span>

---
* **Estado**: **Aceptada**
* **Fecha**:
* **Participantes**: [Mati y Leo]

### Contexto:
Cuando nuevos hechos son creados en servicios de fuente externos, estos notifican automáticamente al sistema para mantener la información sincronizada.

### Opciones consideradas

* Única opción: Push-based.
* Pros:
  * Evita polling constante.
  * Datos más inmediatos.
* Contras:
  * Ninguno relevante.

---

## <span style="color:#6f7ede">HechoProvider como Facade en la capa service</span>

---
* **Estado**: **Aceptada**
* **Fecha**:
* **Participantes**: [Mati y Leo]

### Contexto:
`HechoProvider` provee una interfaz simple para otros servicios (como `NavegacionService`), ocultando la complejidad de unir colecciones, fuentes y hechos.

### Opcion 1 (elegida)
Usar un Facade para facilitar la obtención de hechos de una `Coleccion` X
* Pros:
  * Abstracción de lógica compleja.
  * Código más limpio y fácil de mantener.
* Contras:
  * Ninguno relevante.

### Opcion 2 (no elegida)
Dejar 4 servicios inyectados en Coleccion
* Pros:
  * Fácil e intuitivo de implementar
* Contras:
  * Coleccion hace demasiado --> evade principio S de SOLID
  * Acoplamiento excesivo

---

## <span style="color:#6f7ede">Trazabilidad de cambios de estado con entidad CambioDeEstado</span>

---
* **Estado**: **Aceptada**
* **Fecha**:
* **Participantes**: [Mati y Leo]

### Contexto:
Cada solicitud de eliminación guarda sus cambios de estado en una entidad separada para mantener trazabilidad de cuándo, quién y a qué estado se transicionó.

### Opciones consideradas

* Única opción: entidad `CambioDeEstado`.
* Pros:
  * Trazabilidad completa.
  * Consulta de histórico de estados sencilla.
* Contras:
  * Ninguno relevante.

---

## <span style="color:#6f7ede">Modelado de Usuario para trazabilidad</span>

---
* **Estado**: **Aceptada**
* **Fecha**:
* **Participantes**: [Mati y Leo]

### Contexto:
La clase `Usuario` permite saber quién realiza acciones relevantes, como cambios de estado en solicitudes.

### Opciones consideradas

* Única opción: modelar `Usuario`.
* Pros:
  * Garantiza trazabilidad.
* Contras:
  * Ninguno relevante.

---

## <span style="color:#6f7ede">FiltrosDTO para manejar queryParams</span>

---
* **Estado**: **Aceptada**
* **Fecha**:
* **Participantes**: [Mati y Leo]

### Contexto:
Se utiliza `FiltrosDTO` para agrupar valores de queryParams (ej. `latitud`, `longitud`, `fecha`) y evitar métodos con listas extensas de parámetros.

### Opcion 1 (elegida)
Usar una clase FiltrosDTO.
* Pros:
  * Código más limpio.
  * Fácil de mantener.
* Contras:
  * Ninguno relevante.

### Opcion 2 (no elegida)
Dejar con @PathVariable toda posibilidad de Query Param que pudiese llegar a la API
* Pros:
  * Nada.
* Contras:
  * Code smell de parámetros largos.
  * No extensible ya que si surge uno nuevo, hay que ir al endpoint a agregar el nuevo criterio, y luego también ir al 
  factory a agregar.

---

## <span style="color:#6f7ede">FactoryCriterio para crear criterios compuestos</span>

---
* **Estado**: **Aceptada**
* **Fecha**:
* **Participantes**: [Mati y Leo]

### Contexto:
`FactoryCriterio` construye `CriterioDePertenencia` combinando criterios individuales, comenzando con un `CriterioSmoke` como base concatenadora.

### Opciones consideradas

* Única opción: usar `FactoryCriterio`.
* Pros:
  * Evita lógica repetida.
  * Facilita extensión de nuevos criterios.
* Contras:
  * Ninguno relevante.


## <span style="color:#6f7ede">Modelado de Hechos Concensuados con entidad intermedia</span>

---

* **Estado**: **Aceptada** proveniente de una **Refactorización**
* **Fecha**: 21/08/2025
* **Participantes**: [Mati y Leo]
### Contexto:
Aparece la necesidad de representar el 
estado de consenso de los Hechos dentro de diferentes Colecciones.

* Un `Hecho` puede pertenecer a múltiples `Coleccion` a través de distintas `Fuente`.

* Cada `Coleccion` ejecuta su propio `IAlgoritmoConsenso`, por lo cual un mismo `Hecho` puede estar consensuado en una colección y no en otra.

* No es posible modelar esta información como un simple booleano dentro de `Hecho`, ya que el consenso depende del contexto de la colección y de la fuente.

El problema es cómo representar esta relación de manera clara, extensible y fácil de consultar/persistir, sin duplicar información ni acoplarla erróneamente a las entidades principales.
### Opciones consideradas

---

#### Opción 1: Booleano dentro de Hecho (Propuesta en la entrega 3)
* Pros

    * Implementación sencilla.
    * Consulta rápida del estado consensuado.

* Contras

    * Incorrecto conceptualmente: el consenso no es propiedad del hecho, sino de la relación con una colección.
    * Imposible representar que un hecho esté consensuado en una colección y no en otra. 
    * Difícil de mantener y escalar.

#### Opción 2: Entidad intermedia HechoConsensuado (Actual)
* Pros
  * Modela correctamente la relación `Coleccion–Hecho`(y opcionalmente `Fuente`). 
  * Permite guardar el estado de consenso de forma independiente. 
  * Se puede persistir fácilmente en base de datos (tabla relacional `coleccion_hecho_consenso`). 
  * **Extensible**: se puede agregar información como score del algoritmo, histórico de evaluaciones, fecha de última modificación. 
  * Facilita el recalculo con cronjobs y consultas rápidas posteriores.
* Contras
  * Mayor complejidad del modelo 
  * Hay que crear una tabla adicional


--------------------------------------------------------------------------------------------------

## <span style="color:#6f7ede">Siguiente decision</span>
