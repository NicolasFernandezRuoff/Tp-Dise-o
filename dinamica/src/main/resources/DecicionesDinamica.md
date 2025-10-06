# Decisiones de Diseño

## <span style="color:#6f7ede">Módulo de Dinámica</span>

---

* **Estado**: **Aceptada**
* **Fecha**: **10/9/2025**
* **Participantes**: Facu, Nico Fernandez

---

### Contexto
El módulo de **Dinámica** se encarga de:
- **Guardar hechos**.
- **Gestionar solicitudes de modificación**.
- **Exponer endpoints** para el consumo por parte del módulo de **Agregación**.

Criterios principales:
- Extensibilidad, Claridad

---





## como modelar la solicitud de modificacion

#### **Opción 1: que una solicitud tenga un hecho (Elegida)**
**Pros**
- es mas sencillo de manejar y guardar
- mas sencillo de manejar porque no hay que considerar la granularidad de poder generar una solicitud con 1 campo o todos
- mas sencillo de guardar porque simplemente se pisa las partes del hecho modificables

**Contras**
- cuando se desea crear una solicitud se le debe pasar toda la informacion necesaria para un hecho

---

#### **Opción 2: que una solicitud tenga una lista de entidades que cada una represente un campo de un hecho **
**Pros**
- le da granularidad completa para modificar un hecho

**Contras**
- es mucho mas complejo de manejar


---
## como modelar el hecho dentro de la solicitud de modificacion


#### **Opción 1: usar la misma entidad de un hecho **

**Pros**
- mas simple

**Contras**
- hay que hacer alguna diferenciacion con los hechos que se guardan, ya que si no se hace en la base de datos no se puede diferenciar entre un hecho y una solicitud de modificacion de un hecho



#### **Opción 2: crear una entidad hechoPropuesto (elegida) **
**Pros**
- se diferencia de forma mucho mas facil de los hechos

**Contras**
- añade mas complejidad al dominio
