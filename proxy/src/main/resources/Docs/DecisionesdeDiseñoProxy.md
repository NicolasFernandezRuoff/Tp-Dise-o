# Decisiones de Diseño 🚀

## <span style="color:#6f7ede">Módulo Proxy</span>

---

* **Estado**: **Aceptada**
* **Fecha**: 29/08/2025
* **Participantes**: [Nico, Facu]

---

### Contexto
El módulo de **Proxy** se encarga de mediar entre el sistema interno y servicios externos (otros Metamapas o la API de la Cátedra).  
El diseño debe priorizar:
- **Performance** (evitar tiempos de espera altos en cada consulta).
- **Cohesión** (manejo uniforme de fuentes externas).
- **Extensibilidad** (incorporación de nuevos orígenes de datos sin romper el diseño).
- **Bajo acoplamiento** en las comunicaciones.

---

### Opciones consideradas

#### **Opción 1: Acceso directo a APIs externas sin capas**
**Pros**
- Simplicidad inicial.
- Menor cantidad de abstracciones.

**Contras**
- Altos tiempos de espera al consultar en vivo.
- Lógica de negocio acoplada a detalles de comunicación externa.
- Difícil de extender o mantener.

---

#### **Opción 2: Diseño por capas con patrones de diseño (Elegida)**

**Pros**

1. **Repositorios diferenciados**
    - **Hechos en memoria (API Cátedra)**: se cachean y se actualizan con un **Scheduler**, evitando múltiples llamados costosos.
    - **Hechos de otros Metamapas**: se consultan en vivo según la consigna (no se almacenan).
    - **Repositorio de fuentes**: mantiene las referencias centralizadas.

2. **Gestión de performance mediante Scheduler**
    - Actualiza periódicamente los hechos en memoria desde la API de la Cátedra.
    - Reduce la latencia en los GET.

3. **Comunicación desacoplada**
    - **Adapters** para estandarizar la interacción con servicios externos (API Cátedra, otros Metamapas y Agregacion por medio del pushbase).
    - Ocultan particularidades de cada origen y facilitan la extensibilidad.

4. **Unificación de filtros**
    - Se estandarizan reglas de filtrado, independientemente del origen de datos.
    - Los **Adapters** colaboran para que las respuestas se manejen de forma homogénea.

5. **Notificación a otros módulos**
    - **Pushbase** al crear nuevas fuentes → se informa automáticamente al módulo de Agregación.

6. **Manejo de errores y validaciones**
    - **Errores personalizados**: respuestas claras y controladas ante fallos de servicios externos o internos.

7. **Separación entre API y dominio**
    - **DTOs** para exponer datos sin acoplar el modelo interno.

**Contras**
- Mayor complejidad inicial en la implementación.
- Requiere coordinación de contratos entre repositorios, adapters y servicios.

---
