# Arquitectura AWS – Insurance Service

## Visión general

Propuesta simple y funcional para desplegar el backend de la aseguradora en AWS. La prioridad es estabilidad y seguridad básica sin sobreingeniería — no es un sistema transaccional crítico, por lo que no se justifica una arquitectura de alta disponibilidad compleja.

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
│   - Despliega el JAR de Spring Boot directamente
│   - Auto-scaling opcional por CPU
    │
    ├──────────────────────────┐
    ▼                          ▼
Amazon RDS PostgreSQL     Secrets Manager
    - Single-AZ               - Credenciales DB
    - Backups automáticos      - Variables sensibles
    │
    ▼
CloudWatch
    - Logs de aplicación
    - Alarmas en errores 5xx y CPU alta
```

---

## Componentes y justificación

| Componente | Propósito | Por qué este |
|---|---|---|
| **Route 53** | DNS del dominio | Nativo de AWS, integración directa con ALB |
| **ALB** | Entrada de tráfico, HTTPS, health checks | Necesario incluso con una sola instancia para SSL y monitoreo |
| **Elastic Beanstalk** | Ejecuta el JAR de Spring Boot | Sin gestión de servidores; sube el JAR y gestiona el ambiente automáticamente |
| **RDS PostgreSQL** | Base de datos principal | Managed, backups automáticos, mismo motor que en desarrollo |
| **Secrets Manager** | Credenciales seguras | Evita variables sensibles hardcodeadas o expuestas en propiedades |
| **CloudWatch** | Logs y alertas básicas | Nativo, sin configuración adicional significativa |

---

## Por qué Elastic Beanstalk y no ECS/Fargate

Para un único servicio Spring Boot, Beanstalk es la opción más directa:

- Sube el JAR sin necesidad de construir imágenes Docker
- Gestiona el servidor, el auto-scaling y el ALB automáticamente
- CI/CD integrado con CodePipeline sin complejidad adicional
- Rollback de versiones con un clic

ECS/Fargate tendría sentido si el proyecto evoluciona a múltiples servicios independientes o se requiere contenedores por política del equipo.

---

## Base de datos

- **Motor:** PostgreSQL — mismo motor usado en desarrollo, sin fricción en el deploy
- **Configuración:** Single-AZ — suficiente para una aseguradora sin transacciones críticas en tiempo real
- **Backups:** automáticos diarios con retención de 7 días
- **Migraciones:** Liquibase corre al iniciar la aplicación
- **Acceso:** solo desde dentro de la VPC, sin IP pública expuesta

---

## Seguridad

| Medida | Implementación |
|---|---|
| HTTPS | Certificado SSL con ACM (gratis) en el ALB |
| Red | RDS en subnet privada, sin acceso público |
| Credenciales | Secrets Manager en lugar de variables de entorno planas |
| IAM | Rol mínimo necesario para la instancia de Beanstalk |

---

## CI/CD

```
GitHub → CodePipeline → CodeBuild → Elastic Beanstalk
```

1. Push a `main`
2. CodeBuild ejecuta `mvn clean package` y los tests con JaCoCo
3. Si pasan, despliega automáticamente el nuevo JAR en Beanstalk

---

## Cuándo escalar esta arquitectura

Esta propuesta es adecuada para el estado actual del proyecto. Los siguientes pasos naturales serían:

- **Mayor tráfico sostenido** → activar auto-scaling en Beanstalk
- **Reportes pesados** → agregar una RDS Read Replica para no afectar la app principal
- **Zero-downtime en deploys** → configurar Blue/Green deployment en Beanstalk
- **Crecimiento a múltiples servicios** → migrar a ECS Fargate con servicios independientes para clientes y pólizas
