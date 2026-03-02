# Insurance Service

Solución backend para gestión de seguros con clientes y tres tipos de pólizas: Vida, Vehículo y Salud.

## Requisitos

- **Java 21**
- **Maven 3.8+**

## Ejecución local

```bash
# Compilar
mvn clean install

# Ejecutar
mvn spring-boot:run

# Generar Documentación
mvn javadoc:javadoc

# Generar Coverage
mvn clean test jacoco:report
```

La aplicación se inicia en `http://localhost:8080`. La ruta raíz devuelve: **Bienvenido a la Aseguradora**.

## Arquitectura del proyecto

El proyecto sigue una arquitectura **MVC (Model-View-Controller)** adaptada a una API REST, organizada en capas bien definidas:

- **Controller**: recibe las solicitudes HTTP y delega al servicio correspondiente.
- **Service**: contiene la lógica de negocio.
- **Repository**: acceso a datos mediante Spring Data JPA.
- **Model**: entidades JPA que representan el dominio.
- **DTO**: objetos de transferencia de datos separados de las entidades, con el fin de controlar exactamente qué información se expone en las solicitudes y respuestas, evitando exposición innecesaria de datos internos.
- **Mapper**: conversión entre entidades y DTOs mediante MapStruct.

### Escalabilidad y evolución

La estructura está pensada para crecer. Algunas mejoras naturales a futuro:

- **Microservicios**: la separación entre gestión de clientes y gestión de pólizas es un corte natural para dividir en servicios independientes si la carga o los equipos crecen. Al ser un ejercicio acotado, se optó por mantenerlo como un monolito bien organizado sin agregar complejidad innecesaria.
- **Nuevos tipos de póliza**: la jerarquía de entidades con herencia (`JOINED`) permite agregar nuevos tipos sin modificar la estructura base.
- **Autenticación**: la capa de controllers está lista para agregar Spring Security con JWT sin cambios estructurales.

---

## API REST

### Swagger / OpenAPI

Documentación interactiva disponible en:

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs

### Bienvenida

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/` | Mensaje de bienvenida |

### Clientes (`/clientes`)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/clientes` | Crear cliente |
| PUT | `/clientes/{id}` | Actualizar cliente |
| GET | `/clientes/{id}` | Obtener cliente por ID |
| GET | `/clientes` | Listar todos los clientes |
| DELETE | `/clientes/{id}` | Eliminar cliente |

### Pólizas (`/polizas`)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/polizas/vida` | Crear póliza de vida (1 por cliente, máx. 2 beneficiarios) |
| POST | `/polizas/vehiculo` | Crear póliza de vehículo (N vehículos por cliente) |
| POST | `/polizas/salud` | Crear póliza de salud (solo cliente, con padres o con familia) |
| GET | `/polizas/{id}` | Detalle de póliza |
| GET | `/polizas/{id}/beneficiarios` | Listar beneficiarios de la póliza |
| GET | `/polizas/cliente/{id}` | Listar pólizas por cliente |

---

## Reglas de negocio

- **Vida**: 1 póliza por cliente; máximo 2 beneficiarios
- **Vehículo**: N pólizas por cliente (sin límite)
- **Salud**:
  - Solo cliente
  - Cliente + padres (cargo adicional por padre)
  - Cliente + cónyuge + hijos (cargo adicional por dependiente)

### ¿Por qué tanto Póliza Vida como Póliza Salud tienen beneficiarios?

Aunque ambas manejan beneficiarios, cumplen roles distintos dentro del dominio:

| Tipo | Quiénes son | Para qué |
|------|-------------|----------|
| **PolizaVida** | Personas designadas libremente por el cliente | Reciben la indemnización económica en caso de fallecimiento del asegurado. No necesariamente son familiares. |
| **PolizaSalud** | Familiares directos del cliente (padres, cónyuge, hijos) | Personas cubiertas médicamente bajo la misma póliza. Su parentesco determina la tarifa adicional. |

Esta distinción justifica que `Beneficiario` tenga un campo `parentesco` opcional: obligatorio en Salud (define la cobertura y el costo), opcional en Vida (solo identifica al receptor del beneficio).

---

## Stack técnico

| Tecnología | Propósito |
|------------|-----------|
| Java 21 | Lenguaje |
| Spring Boot 3.5.11 | Framework web / JPA |
| H2 (memoria) | Base de datos (desarrollo) |
| Liquibase | Versionado de esquema DB |
| springdoc-openapi | Documentación Swagger |
| MapStruct | Mapeo DTO ↔ entidad |
| JaCoCo | Cobertura de tests (mín. 80%) |

## Estructura del proyecto

```
src/main/java/com/davi/insurance/insurance_service/
├── controller/      # REST controllers
├── service/         # Lógica de negocio
├── repository/      # JPA repositories
├── model/           # Entidades y enums
├── dto/             # Request/Response DTOs
├── mapper/          # MapStruct mappers
└── exception/       # Manejo de excepciones
```

## Tests

```bash
mvn test
```

Los tests incluyen cobertura con JaCoCo (80% mínimo). El reporte se genera en `target/site/jacoco/index.html`.

## Postman

Colección con todos los endpoints en `postman/Insurance-Service.postman_collection.json`. Importar en Postman con las variables `baseUrl`: `http://localhost:8080`, `clienteId`: 1 y `polizaId`: 1.

## Liquibase Context

Se recomienda usar **Liquibase Context** para controlar qué migraciones se ejecutan en cada entorno:

- **dev**: incluir datos de prueba o cambios experimentales
- **test**: solo esquema, sin datos sensibles
- **prod**: solo cambios aplicados y validados

Ejemplo en `db.changelog-master.yaml`:

```yaml
include:
  - file: db/changelog/scripts/v1.0.0/001-create-cliente.yaml
    context: dev,test,prod
```

En `application.properties`: `spring.liquibase.contexts=dev`

---

## Prueba Técnica Senior – Secciones adicionales

### 2. Base de datos – Optimización de consultas

**Problema:** Consulta lenta sobre `orders` (10M registros) y `customers` (500K) filtrando por país México:

```sql
SELECT o.order_id, o.order_date, c.customer_name, o.total_amount
FROM orders o
JOIN customers c ON o.customer_id = c.customer_id
WHERE c.country = 'México';
```

**Estrategias recomendadas:**

| Estrategia | Descripción | Por qué |
|------------|-------------|---------|
| **1. Índice simple** | `CREATE INDEX idx_customers_country ON customers(country);` | Evita el escaneo completo de 500K clientes al filtrar por país |
| **2. Índice compuesto** | `CREATE INDEX idx_orders_customer_date ON orders(customer_id, order_date);` | Optimiza el JOIN y el ordenamiento por fecha en una sola estructura |
| **3. Vista materializada** | Vista pre-calculada con los `orders` de clientes de México | Elimina la necesidad de re-ejecutar el JOIN y filtro en cada consulta; ideal para reportes frecuentes |

---

### 3. Control de versiones

**Situación:** Estás en `feature/new-login`. En `main` se fusionó un cambio crítico que corrige un bug de seguridad y necesitas incorporarlo en tu rama sin traer el resto de cambios de `main`.

**Solución: Cherry-pick**

```bash
# 1. Identificar el hash del commit en main
git log main --oneline -5

# 2. Aplicar solo ese commit en la rama actual
git cherry-pick <hash-del-commit>
```

**Por qué Cherry-pick:** Permite aplicar uno o varios commits concretos sin fusionar toda la rama. Ideal para correcciones urgentes que no requieren sincronizar todo el historial.

---

## Arquitectura Cloud (AWS)

Propuesta de arquitectura en AWS disponible en:

- [docs/AWS-ARCHITECTURE-PROPOSAL.md](docs/AWS-ARCHITECTURE-PROPOSAL.md)

Incluye diagrama, justificación de componentes, seguridad y CI/CD.

## Capturas de tests

### Cliente
![Pruebas Cliente](resources/Cliente_Test.png)

### Póliza
![Pruebas Totales](resources/Poliza_Test.png)

---

## Repositorio de Git

### Built With

* [IntelliJ](https://www.jetbrains.com/es-es/idea/) - The develop enviroment
* [Maven](https://maven.apache.org/) - Dependency Management
* [JUnit](https://junit.org/junit5/) - Used to generate Unitary Test


### Autor

* **Juan Carlos García** - *Initial work* - [IJuanchoG](https://github.com/IJuanchoG)
Juan Carlos García Garzón

### Link del Repositorio
* GitHub [Insurance-service](https://github.com/IJuanchoG/insurance-service)