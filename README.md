# 🗺️ MetaMapa - Arquitectura y Documentación Técnica

**MetaMapa** es un sistema distribuido y modular de alta complejidad diseñado para gestionar, integrar y validar colaborativamente hechos geolocalizados que afectan a la sociedad. 

El sistema no solo actúa como un repositorio de información, sino que implementa motores de normalización de datos, algoritmos de consenso para validar la veracidad de la información ciudadana, detección de spam mediante procesamiento de lenguaje natural y múltiples interfaces de consulta (REST y GraphQL).

---

## 🏛️ Arquitectura Orientada a Microservicios

El proyecto está diseñado bajo una arquitectura de microservicios pura utilizando el ecosistema de **Spring Boot** . Esta decisión arquitectónica garantiza el bajo acoplamiento, la escalabilidad independiente de los dominios de negocio y la tolerancia a fallos.


### Pilares Arquitectónicos:
1. **API Gateway (Patrón Gateway):** Punto de entrada único. Desacopla a los clientes de la topología interna. Se encarga del enrutamiento dinámico, la seguridad perimetral, el Rate Limiting y el filtrado de IPs.
2. **Service Discovery (Patrón Registry):** Implementado con **Eureka**. Los microservicios no conocen las IPs de sus pares; se registran y descubren dinámicamente, permitiendo el balanceo de carga en la capa de red.
3. **Database per Service:** Cada microservicio de negocio es dueño absoluto de su modelo de datos y posee su propia base de datos **MySQL**.
4. **Comunicación Reactiva No Bloqueante:** Toda la comunicación inter-servicio (Síncrona) se realiza utilizando `WebClient` de Spring WebFlux, optimizando el uso de hilos.

---

## 🧩 Ecosistema de Módulos

El proyecto es un sistema multi-módulo de Maven compuesto por 9 servicios altamente cohesivos:

1. **`agregador`:** El cerebro del sistema. Orquesta las fuentes de datos, gestiona las colecciones, ejecuta los motores de filtrado, normaliza categorías contra Elasticsearch y expone las APIs principales (REST y GraphQL).
2. **`dinamica` :** Gestiona el ciclo de vida de los hechos propuestos por los usuarios aportantes, manejando las solicitudes de modificación y altas de nuevos sucesos.
3. **`estatica` :** Responsable de la carga masiva de datos a través de archivos (CSV).
4. **`proxy`:** Se conecta a APIs de terceros (como la API de la cátedra u otros MetaMapas) para extraer e inyectar hechos al sistema.
5. **`auth-sso`:** Servidor de identidad y autorización. Genera, firma y valida tokens JWT.
6. **`frontend` :** Aplicación web que consume al resto de los microservicios.
7. **`estadisticas` :** Consume datos del Agregador para calcular, almacenar y exportar (en CSV) métricas clave del sistema.
8. **`apiGateway`:** Enrutador perimetral de Spring Cloud.
9. **`serviceRegistry`:** Servidor Eureka.

---

## 🛠️ Patrones de Diseño Aplicados

Para resolver la alta complejidad del dominio, el sistema implementa múltiples patrones de diseño y arquitectónicos:

### Patrones Estructurales y de Comportamiento
* **Strategy:** 
  * **Lectura de Archivos:** El servicio `estatica` utiliza un `LectorArchivoStrategy` (ej. `LectorCsvStrategy`) que permite cambiar en tiempo de ejecución el algoritmo de parseo según el formato de entrada.
  * **Motor de Consenso:** Cada colección define dinámicamente cómo un hecho se aprueba mediante estrategias intercambiables (`ConsensoAbsoluto`, `MayoriaSimple`, `MultiplesMenciones`, `SinConsenso`).
* **Composite & Criteria:**  El `agregador` cuenta con un potente motor de filtrado. Permite anidar operadores lógicos (`FiltroAND`, `FiltroOR`, `FiltroNOT`) con criterios hoja (`FiltroCategoria`, `FiltroUbicacion`, etc.) armando árboles de condiciones complejos de forma dinámica.
* **Adapter:** Se utiliza en la capa de infraestructura del `proxy` (`CatedraAdapter`, `MetaMapaAdapter`) para traducir modelos de datos externos al modelo de dominio interno.
* **Factory:** Implementado en `AlgoritmoConsensoFactory` para instanciar la estrategia de consenso correcta basada en la configuración de la base de datos.

### Patrones de Resiliencia y Rendimiento
* **Retry / Backoff Exponencial:** Implementado en el cliente de **GeoRef** (`GeorefAdapter`). Ante errores `429 Too Many Requests` de la API gubernamental, el sistema reintenta la petición con esperas progresivas en lugar de fallar inmediatamente.
* **Caché Distribuido (Redis):** Utilizado por el `GeoCacheService` para guardar ubicaciones ya resueltas y por el API Gateway para mantener contadores de peticiones rápidos.

---

## 📊 Integración GraphQL

Para evitar los problemas clásicos de las APIs REST (Over-fetching y Under-fetching), el `agregador` expone una interfaz **GraphQL**. 
Controladores como `ColeccionControllerGraphQL` y `NavegacionControllerGraphQL` permiten que los clientes (como el Frontend) soliciten estructuras de grafos exactas. Por ejemplo, se puede pedir una colección, y dentro de la misma petición, solicitar solo los títulos de sus hechos aprobados y el nombre de la provincia a la que pertenecen, reduciendo drásticamente el payload de red.

---

## 🖥️ Capa Frontend y Experiencia de Usuario

El módulo `frontend` es una aplicación basada en **Spring MVC y Thymeleaf** con *Server-Side Rendering* (SSR). Se encarga de ensamblar las vistas de cara al usuario final interactuando de forma reactiva con el ecosistema de microservicios.

**Integración OAuth2 y SSO:**
La autenticación es híbrida. Si bien el backend se maneja de forma *stateless* con JWT, el Frontend actúa como cliente OAuth2 (OpenID Connect). 
A través de un `CustomOAuth2UserService`, los usuarios pueden iniciar sesión con **Google, Microsoft, Facebook o Discord**. Al autenticarse, el Frontend negocia con el `auth-sso` la creación transparente del usuario local y la obtención de los pares de tokens (Access y Refresh).

---

## 🧠 Motores de Lógica y Procesamiento Avanzado

El sistema no confía en la entrada del usuario y ejecuta pipelines de procesamiento pesado en background (`@Scheduled`):

1. **Sincronización Semántica (Elasticsearch):** Las categorías crudas que ingresan al sistema se cruzan contra un índice de **Elasticsearch**. Un `ElasticSyncScheduler` indexa incrementalmente las nuevas categorías, permitiendo búsquedas *Fuzzy* (tolerantes a errores ortográficos) durante la normalización de datos.
2. **Detección de Spam con NLP (TF-IDF):**
   Las solicitudes de eliminación requieren un motivo. Para evitar moderación humana constante, el sistema utiliza un modelo matemático de **Term Frequency – Inverse Document Frequency (TF-IDF)** (`SpamDetectorTFIDF`). A partir de un corpus de entrenamiento (`corpus.txt`), vectoriza el texto ingresado y determina estadísticamente si el argumento es válido o es spam.
3. **Schedulers de Refresco y Consenso:**
   Demonios internos que barren las bases de datos periódicamente para ejecutar los algoritmos de validación ciudadana (`ConsensoScheduler`) y buscar novedades en las APIs externas (`HechosScheduler`).

---

## 🛡️ Seguridad Perimetral e Interna

- **JSON Web Tokens (JWT):** Autenticación sin estado. Tokens firmados simétricamente con tiempo de vida corto (15 min) para *Access* y largo (7 días) para *Refresh*. Los filtros (`JwtAuthenticationFilter`) validan las firmas en cada microservicio de manera autónoma.
- **Rate Limiting:** El API Gateway utiliza Redis para llevar un control de la tasa de peticiones basándose en la IP real del cliente (extrayéndola del header `X-Forwarded-For`).
- **IP Filtering:** Un `IpFilterGatewayFilterFactory` personalizado permite configurar listas blancas (Whitelist) y negras (Blacklist) a nivel del Gateway, bloqueando el tráfico malicioso en el borde de la red antes de que alcance la lógica de negocio.
- **Monitoreo de Excepciones:** Integración nativa de **Sentry** en todos los módulos (`SENTRY_DSN`) para agrupar y trazar errores distribuidos en tiempo real.

---

## 🐳 Despliegue (Dockerización)

Todo el ecosistema está preparado para entornos efímeros mediante contenedores. Se utiliza un **Dockerfile Multi-Stage**:
1. **Builder Stage:** Utiliza `maven:3.8.5-openjdk-17` para resolver dependencias y compilar los JARs inyectando las variables de Sentry.
2. **Runtime Stage:** Utiliza una imagen mínima `eclipse-temurin:17-jre-alpine` para ejecutar la aplicación reduciendo la superficie de ataque y el tamaño de la imagen.

El orquestador local **`docker-compose.yml`** levanta la infraestructura completa (múltiples MySQL, Redis), los servicios base (Gateway, Eureka) y los de dominio en una red puente genérica (`mi-red`).



