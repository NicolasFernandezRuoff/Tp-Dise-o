# Decisiones de Diseño 🚀

## <span style="color:#6f7ede">Módulo de Estática</span>

---

* **Estado**: **Aceptada**
* **Fecha**: 29/08/2025
* **Participantes**: [Nico, Facu]

---

### Contexto
El módulo de **Estática** debe manejar **hechos** y **fuentes** sin persistencia en base de datos (uso de **.csv**), priorizando:
- **Performance en consultas** (evitar releer datos innecesariamente).
- **Extensibilidad** (posibilidad de soportar nuevos formatos de entrada).
- **Bajo acoplamiento** con el módulo de **Agregación**, pero con comunicación fluida.
- **Manejo uniforme** de errores y validaciones en la capa de servicio.

---

### Opciones consideradas

#### **Opción 1: Manejo directo en memoria sin capas**
**Pros**
- Implementación rápida.
- Sin necesidad de repositorios ni abstracciones.

**Contras**
- No separa responsabilidades.
- Dificultad para escalar y mantener.
- Acopla la lógica de persistencia/lectura con la lógica de negocio.

---

#### **Opción 2: Diseño por capas con patrones de diseño (Elegida)**

**Pros**

1. **Repositorios diferenciados**
  - **Hechos en memoria**: evita releer en cada GET, optimiza performance.
  - **Fuentes con paths relativos**: manejo claro de CSV como fuente primaria.
  - *Nota*: no se necesita scheduler ya que los CSV no se actualizan dinámicamente.

2. **Gestión de errores y validaciones**
  - **ErrorHandler personalizado**: respuestas de error consistentes y personalizables.
  - **Validadores centralizados**: evita duplicación y asegura integridad.

3. **Comunicación desacoplada con Agregación**
  - **Pushbase + Adapter**: notificación automática cuando se crean nuevas fuentes vía POST.
  - Reduce acoplamiento y asegura integración estable.

4. **Extensibilidad en lectores**
  - **Patrón Strategy**: permite agregar nuevos formatos (ej. JSON, XML) sin modificar código existente.
  - Lectores intercambiables en tiempo de ejecución.

5. **Separación entre API y dominio**
  - **DTOs** para exponer datos, ocultando la estructura interna.

6. **Carga inicial optimizada**
  - Al iniciar el módulo de Estática:
    - Se cargan los CSV automáticamente.
    - Se notifica al módulo de Agregación mediante pushbase.

**Contras**
- Mayor complejidad inicial en la implementación.
- Requiere contratos e interfaces bien definidos para mantener cohesión.



---
