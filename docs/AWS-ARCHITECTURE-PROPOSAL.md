# Arquitectura AWS – Insurance Service

## Visión general

Propuesta simple para un backend de aseguradora. No requiere alta disponibilidad crítica (ya que no es banca ni e-commerce), pero sí estabilidad, seguridad básica y capacidad de escalar si crece la demanda.

---

## Diagrama

```
Internet
    │
    ▼
Route 53 (DNS)
    │
    ▼
Application Load Balancer (ALB)
│   - HTTPS / SSL termination
│   - Health checks
    │
    ▼
Elastic Beanstalk
│   - Spring Boot (JAR)
│   - 1 instancia t3.small en prod
│   - Auto-scaling opcional (CPU > 70%)
    │
    ├──────────────────────────┐
    ▼                          ▼
Amazon RDS PostgreSQL     Secrets Manager
│   - Single-AZ prod      │   - Credenciales DB
│   - t3.micro / t3.small │   - Variables sensibles
│   - Backup automático
    │
    ▼
CloudWatch
    - Logs de aplicación
    - Alarma en errores 5xx
    - Alarma en CPU alta
```

---

## Componentes

| Componente | Para qué sirve | Por qué este |
|---|---|---|
| **Route 53** | DNS del dominio | Simple, nativo AWS |
| **ALB** | Recibe tráfico, HTTPS, health checks | Necesario aunque sea 1 instancia |
| **Elastic Beanstalk** | Corre el JAR de Spring Boot | Sin gestión de servidores, CI/CD incluido |
| **RDS PostgreSQL** | Base de datos principal | Managed, backups automáticos, fácil de escalar |
| **Secrets Manager** | Credenciales seguras | Evita variables hardcodeadas |
| **CloudWatch** | Logs y alertas básicas | sin costo adicional significativo y permite mantener una trazabilidad de la app |

---

## Por qué Elastic Beanstalk y no ECS/Fargate

Para un backend sencillo sin microservicios, Beanstalk es suficiente y más simple:

- Sube el JAR directamente, sin necesidad de Docker
- Maneja el servidor, el auto-scaling y el balanceador automáticamente
- Configuración mínima comparado con ECS
- Fácil rollback de versiones
- CI/CD con CodePipeline sin complejidad extra

ECS/Fargate tendría sentido si el proyecto crece a múltiples servicios o se requiere contenedores por política de la empresa.

---

## Base de datos

- **Motor:** PostgreSQL (compatible con lo que ya tienes en local)
- **Instancia prod:** `t3.small` Single-AZ (no Multi-AZ — no es transaccional crítico)
- **Backups:** automáticos diarios, retención 7 días
- **Migraciones:** Liquibase corre al iniciar la aplicación en Beanstalk
- **Acceso:** solo desde la VPC, sin IP pública

---

## Seguridad (lo esencial)

| Medida | Implementación |
|---|---|
| HTTPS | Certificado SSL gratis con ACM en el ALB |
| Red | RDS en subnet privada, sin acceso público |
| Credenciales | Secrets Manager, no variables de entorno planas |
| IAM | Rol mínimo para la instancia Beanstalk |

---

## CI/CD

```
GitHub → CodePipeline → CodeBuild → Elastic Beanstalk
```

1. Push a `main`
2. CodeBuild corre `mvn clean package` y los tests
3. Si pasan, despliega el nuevo JAR en Beanstalk automáticamente

---

## Ambientes

| Ambiente | Instancia App | Instancia DB | Multi-AZ |
|---|---|---|---|
| **Dev** | t3.micro | t3.micro | No |
| **Prod** | t3.small | t3.small | No (opcional futuro) |

---

## Cuándo escalar esta arquitectura

Esta propuesta es suficiente hasta que ocurra alguno de estos eventos:

- Más de 10 requests/segundo sostenidos → agregar auto-scaling
- Necesidad de zero-downtime en actualizaciones → Blue/Green deployment en Beanstalk
- Reportes pesados que afectan la app → agregar RDS Read Replica
- Múltiples servicios independientes → migrar a ECS Fargate
