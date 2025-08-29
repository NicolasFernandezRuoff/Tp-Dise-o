# Decisiones de Diseño 🚀

## <span style="color:#6f7ede">Módulo de Estática</span>

---  
* **Estado**: **Aceptada**
* **Fecha**: 29/08/2025
* **Participantes**: [Nico, Facu]

### Contexto:
El módulo de **Estática** requiere un diseño que permita manejar hechos y fuentes sin persistencia en base de datos(.csv), asegurando buena performance en consultas, extensibilidad ante nuevos tipos de lectura, y comunicación fluida con el módulo de **Agregación**. Además, se busca mantener un manejo uniforme de errores y validaciones en la capa de servicio.

### Opciones consideradas

---

#### Opción 1: Manejo directo en memoria sin capas (Malo en este caso)
* Pros
    * Implementación rápida.
    * Sin necesidad de repositorios ni abstracciones.
* Contras
    * No separa responsabilidades.
    * Dificultad para escalar y mantener.
    * Acopla la lógica de persistencia/lectura con la lógica de negocio.

#### Opción 2: Diseño por capas con patrones de diseño (Actual)
* Pros
    * **Repositorios diferenciados**:
        * Uno para hechos en memoria (evita releer en cada GET) -> No hace falta la utilizacion de scheduler ya que los .csv no se actualizan
        * Otro para fuentes con paths relativos de CSV.
    * **ErrorHandler y validadores personalizados**: gestión clara de errores y personalizada y validaciones centralizadas.
    * **Pushbase + Adapter**: notificación automática al modulo de **agregador** cuando se crean fuentes nuevas por medio de un POST, con bajo acoplamiento.
    * **Patrón Strategy para lectores**: fácil extensión si se incorporan nuevos formatos de lectura, intercambiables en ejecución.
    * **DTOs para comunicación**: asegura separación entre entidades internas y API externa.
    * **Carga de paths al inicio**: al prender el módulo de Estática, se cargan los CSV y se notifica a Agregación vía pushbase.
* Contras
    * Mayor complejidad inicial en la implementación.
    * Requiere definir contratos claros entre capas y adaptar interfaces.  
