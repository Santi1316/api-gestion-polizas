# Pólizas API — Prueba Técnica Módulo 2

API REST para la gestión de pólizas de seguro de arrendamiento de inmuebles,
desarrollada como parte de la prueba técnica para Desarrollador TI Sénior.

---

## Tecnologías utilizadas

| Tecnología | Versión |
|---|---------|
| Java | 17.0.12 |
| Spring Boot | 3.5.11 |
| Spring Framework | 6.2.16 |
| Spring Data JPA | 3.5.11 |
| Spring Validation | 3.5.11 |
| Hibernate ORM | 6.6.42.Final |
| H2 Database (in-memory) | 2.3.232 |
| Apache Tomcat (embebido) | 10.1.52 |
| Lombok | 1.18.42 |
| Maven | 3.9.12  |

---

## Cómo ejecutar el proyecto

### Requisitos previos
- Java 17 instalado
- Maven 3.x instalado

### Pasos

**1. Clonar el repositorio**
```bash
git clone https://github.com/Santi1316/api-gestion-polizas.git
cd api-gestion-polizas
```

**2. Compilar y ejecutar**
```bash
mvn spring-boot:run
```

**3. Verificar que arrancó correctamente**

Debe ver en consola:
```
Tomcat started on port 8080
Datos de prueba cargados: 3 pólizas, 3 riesgos
```

La API queda disponible en: `http://localhost:8080`

---

## Seguridad

Todos los endpoints requieren el siguiente header en cada petición:

```
x-api-key: 123456
```

Si no se incluye, la API responde con `401 Unauthorized`.

---

## Endpoints disponibles

### Pólizas

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/v1/polizas` | Listar pólizas. Filtros opcionales: `?tipo=` y `?estado=` |
| GET | `/api/v1/polizas/{id}/riesgos` | Listar riesgos de una póliza |
| POST | `/api/v1/polizas/{id}/renovar` | Renovar póliza (aplica IPC sobre cánon y prima) |
| POST | `/api/v1/polizas/{id}/cancelar` | Cancelar póliza y todos sus riesgos activos |
| POST | `/api/v1/polizas/{id}/riesgos` | Agregar riesgo (solo pólizas COLECTIVAS) |

### Riesgos

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/api/v1/riesgos/{id}/cancelar` | Cancelar un riesgo específico |

### Core Mock

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/core-mock/evento` | Simula el servicio agnóstico del CORE legado (WebLogic) |

---

## Reglas de negocio implementadas

| Regla | Comportamiento |
|---|---|
| Póliza INDIVIDUAL | Solo puede tener 1 riesgo |
| Póliza COLECTIVA | Puede tener uno o muchos riesgos |
| Renovar póliza CANCELADA | Retorna error 400 |
| Cancelar póliza | Cancela en cascada todos los riesgos ACTIVOS |
| Agregar riesgo a INDIVIDUAL | Retorna error 400 |
| Riesgo de póliza INDIVIDUAL | Se cancela cancelando la póliza directamente |
| Cambios de estado | Notifican al CORE transaccional legado vía adapter |

---

## Ejemplos de uso

### Listar todas las pólizas
```bash
curl -H "x-api-key: 123456" http://localhost:8080/api/v1/polizas
```

### Filtrar por tipo y estado
```bash
curl -H "x-api-key: 123456" \
  "http://localhost:8080/api/v1/polizas?tipo=COLECTIVA&estado=ACTIVA"
```

### Ver riesgos de una póliza
```bash
curl -H "x-api-key: 123456" \
  http://localhost:8080/api/v1/polizas/2/riesgos
```

### Renovar póliza
```bash
curl -X POST -H "x-api-key: 123456" \
  http://localhost:8080/api/v1/polizas/1/renovar
```

### Cancelar póliza
```bash
curl -X POST -H "x-api-key: 123456" \
  http://localhost:8080/api/v1/polizas/2/cancelar
```

### Agregar riesgo a póliza colectiva
```bash
curl -X POST http://localhost:8080/api/v1/polizas/2/riesgos \
  -H "x-api-key: 123456" \
  -H "Content-Type: application/json" \
  -d '{
    "direccionInmueble": "Calle 50 # 10-20",
    "ciudadInmueble": "Medellín",
    "nombreArrendatario": "Luis Torres",
    "documentoArrendatario": "71234567",
    "nombreArrendador": "Sandra Ruiz",
    "documentoArrendador": "43123456"
  }'
```

### Cancelar riesgo
```bash
curl -X POST -H "x-api-key: 123456" \
  http://localhost:8080/api/v1/riesgos/1/cancelar
```

### Enviar evento al Core Mock
```bash
curl -X POST http://localhost:8080/core-mock/evento \
  -H "Content-Type: application/json" \
  -d '{"evento": "ACTUALIZACION", "polizaId": 555}'
```

---

## Datos de prueba precargados

Al iniciar la aplicación se cargan automáticamente 3 pólizas:

| ID | Tipo | Estado | Detalle |
|---|---|---|---|
| 1 | INDIVIDUAL | ACTIVA | Con 1 riesgo activo |
| 2 | COLECTIVA | ACTIVA | Con 2 riesgos activos |
| 3 | COLECTIVA | CANCELADA | Para validar reglas de negocio |

---

## Consola de base de datos H2

Disponible en: `http://localhost:8080/h2-console`

| Campo | Valor |
|---|---|
| JDBC URL | `jdbc:h2:mem:polizasdb` |
| User Name | `sa` |
| Password | *(vacío)* |

> La base de datos es in-memory, los datos se reinician cada vez que se reinicia la aplicación.

---

## Estructura del proyecto

```
src/main/java/com/company/polizasapi/
│
├── PolizasApiApplication.java          → Clase principal
│
├── adapter/
│   └── CoreAdapterService.java         → Integración con CORE legado (WebLogic)
│
├── config/
│   ├── ApiKeyFilter.java               → Filtro de seguridad por API Key
│   ├── DataInitializer.java            → Carga de datos de prueba al inicio
│   └── PolizaConstants.java            → Constantes globales del dominio
│
├── controller/
│   ├── PolizaController.java           → Endpoints de pólizas
│   ├── RiesgoController.java           → Endpoints de riesgos
│   └── CoreMockController.java         → Mock del CORE transaccional
│
├── dto/
│   ├── ApiResponse.java                → Envelope estándar de respuestas
│   ├── PolizaDTO.java                  → DTOs de póliza (request/response)
│   └── RiesgoDTO.java                  → DTOs de riesgo (request/response)
│
├── exception/
│   ├── BusinessException.java          → Excepción para reglas de negocio
│   └── GlobalExceptionHandler.java     → Manejo centralizado de errores
│
├── mapper/
│   └── PolizaMapper.java               → Conversión Entity → DTO
│
├── model/
│   ├── Poliza.java                     → Entidad póliza
│   └── Riesgo.java                     → Entidad riesgo
│
├── repository/
│   ├── PolizaRepository.java           → Repositorio JPA pólizas
│   └── RiesgoRepository.java           → Repositorio JPA riesgos
│
└── service/
    └── PolizaService.java              → Toda la lógica de negocio
```

---

## Decisiones de diseño

**Patrón Adapter** — `CoreAdapterService` desacopla el dominio de la integración con el CORE legado. En producción se reemplazaría el log por la llamada real al webservice WebLogic sin tocar ninguna otra clase.

**Envelope estándar** — Todas las respuestas usan `ApiResponse<T>` con los campos `success`, `message`, `data` y `timestamp`, facilitando el consumo desde el frontend.

**GlobalExceptionHandler** — Manejo centralizado de errores. Cualquier excepción de negocio, validación o entidad no encontrada retorna una respuesta estructurada y consistente.

**DTOs separados de entidades** — Las entidades JPA nunca se exponen directamente en la API. El `PolizaMapper` convierte entre capas garantizando el desacoplamiento.

**Transacciones** — Las operaciones de escritura usan `@Transactional` y las de lectura `@Transactional(readOnly = true)` para optimizar el rendimiento.

**Constantes centralizadas** — `PolizaConstants` agrupa todos los mensajes de error y nombres de eventos, eliminando magic strings dispersos en el código.

---

## Pruebas unitarias

Para ejecutar los tests:
```bash
mvn test
```

Cobertura de casos implementados:

| Test | Descripción |
|---|---|
| `renovar_polizaCancelada` | Renovar póliza CANCELADA lanza excepción |
| `renovar_polizaActiva` | IPC se aplica correctamente al cánon y prima |
| `cancelar_poliza` | Cancela en cascada todos los riesgos ACTIVOS |
| `cancelar_polizaYaCancelada` | Cancelar póliza ya CANCELADA lanza excepción |
| `agregarRiesgo_polizaIndividual` | Agregar riesgo a INDIVIDUAL lanza excepción |
| `agregarRiesgo_polizaColectiva` | Riesgo se guarda correctamente en COLECTIVA |
| `cancelarRiesgo_yaCancelado` | Cancelar riesgo ya CANCELADO lanza excepción |
| `renovar_polizaInexistente` | Póliza no encontrada lanza EntityNotFoundException |

---

## Autor

**Robert Santiago Santana Ortega**
Desarrollador de Software Backend — Bogotá D.C., Colombia
2 años de experiencia en desarrollo con Java y Spring Boot

### Decisiones técnicas personales

- **Patrón Adapter** para aislar la integración con el CORE legado,
  permitiendo cambiar la implementación sin afectar el dominio.
- **Envelope `ApiResponse<T>`** en todas las respuestas para estandarizar
  el contrato con el frontend desde el primer día.
- **IPC configurable** en `application.yml` para que el negocio ajuste
  el porcentaje sin modificar código ni redesplegar.
- **`@Transactional(readOnly = true)`** en consultas para optimizar
  el rendimiento desde la capa de servicio.
- **Constantes centralizadas** en `PolizaConstants` para eliminar
  magic strings y facilitar el mantenimiento.
- **Capa `mapper/` independiente** para separar la responsabilidad
  de conversión entre entidades y DTOs del resto de la configuración.
