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

## Reglas de negocio

- **Vida**: 1 póliza por cliente; máximo 2 beneficiarios
- **Vehículo**: N pólizas por cliente (sin límite)
- **Salud**:
  - Solo cliente
  - Cliente + padres (cargo adicional por padre)
  - Cliente + cónyuge + hijos (cargo adicional por dependiente)

### Beneficiarios: diferencias entre Póliza Vida y Póliza Salud

Tanto **PolizaVida** como **PolizaSalud** tienen beneficiarios, pero con un rol distinto:

| Tipo | Relación con el cliente | Propósito |
|------|-------------------------|-----------|
| **PolizaSalud** | Familiares del cliente (padres, cónyuge, hijos) | Personas cubiertas por la póliza de salud junto al cliente. Son familiares que reciben atención médica en la misma póliza. |
| **PolizaVida** | Designados por el cliente | Personas que reciben la indemnización si se cumple la póliza (fallecimiento del asegurado). Son los destinatarios del beneficio económico. |

## Stack técnico

| Tecnología | Propósito |
|------------|-----------|
| Java 21 | Lenguaje |
| Spring Boot 3.5.11 | Framework web / JPA |
| H2 (memoria) | Base de datos (desarrollo) |
| Liquibase | Versionado de esquema DB (ver [Liquibase Context](#liquibase-context) abajo) |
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

Colección con todos los endpoints en `postman/Insurance-Service.postman_collection.json`. Importar en Postman y se encuentra con las variables `baseUrl`: `http://localhost:8080`, `clienteId`:1 y `polizaId`:1.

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

En `application.properties`: `spring.liquibase.contexts=dev` Define el perfil para ejecutar los scripts.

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

| Estrategia | Descripción |Por qué? |
|------------|-------------|---------|
| **1. Índices** | Crear índice en `customers.country`: `CREATE INDEX idx_customers_country ON customers(country);`. | Filtra según el country y reduce la consulta |
| **2. Índice compuesto** | `CREATE INDEX idx_orders_customer_date ON orders(customer_id, order_date);` | Reduce más la consulta buscando directamente por cliente ahorrando recursos en el JOIN y el ORDER BY|
| **3. Vista materializada** | Crear vista materializada `orders` filtradas por clientes de México, actualizada periódicamente o por trigger. |Precalcula y guarda la información para evitar vover a hacer consultas |

---

### 3. Control de versiones

**Situación:** Estás en `feature/new-login`. En `main` se fusionó un cambio crítico que corrige un bug de seguridad y necesitas incorporarlo en tu rama sin traer el resto de cambios de `main`.

**Solución: Cherry-pick**

```bash
# 1. Traer solo ese commit
git cherry-pick <hash-del-commit>
```

**Por qué Cherry-pick:** Permite aplicar uno o varios commits concretos sin fusionar toda la rama. Es ideal para aplicar correciones urgentes en donde no se requiera sincronizar toda la rama.

---

## Arquitectura Cloud (AWS)

Se incluye una propuesta de arquitectura en AWS en:

- [docs/AWS-ARCHITECTURE-PROPOSAL.md](docs/AWS-ARCHITECTURE-PROPOSAL.md)

Incluye diagrama, componentes (ECS Fargate, RDS, ALB, etc.), seguridad y CI/CD.

## Capturas de tests

### Cliente
![Pruebas Cliente](resources/Cliente_Test.png)

### Póliza
![Pruebas Totales](resources/Poliza_Test.png)
