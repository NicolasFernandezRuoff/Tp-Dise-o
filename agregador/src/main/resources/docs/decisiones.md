# Decisiones de Diseño  🚀 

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
