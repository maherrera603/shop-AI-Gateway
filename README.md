# ShopAI API Gateway

API Gateway del ecosistema **ShopAI**, encargado de centralizar el acceso de los clientes a los microservicios de la plataforma y aplicar configuraciones transversales como enrutamiento, CORS y validación de la plataforma de origen.

## Descripción

El Gateway constituye el punto de entrada para los clientes de ShopAI.

Actualmente expone el puerto `3000` y enruta las solicitudes hacia:

- **Identity Service** → `http://localhost:3001`
- **Catalog Service** → `http://localhost:3002`

La comunicación se realiza mediante **Spring Cloud Gateway sobre WebFlux**, manteniendo una arquitectura reactiva.

```text
                    ┌──────────────────────┐
                    │      Clientes        │
                    │                      │
                    │  React Web / Mobile  │
                    │  Desktop Admin       │
                    └──────────┬───────────┘
                               │
                               │ HTTP
                               ▼
                    ┌──────────────────────┐
                    │     API Gateway      │
                    │       :3000          │
                    │                      │
                    │ Spring Cloud Gateway │
                    │      + WebFlux       │
                    └──────────┬───────────┘
                               │
                ┌──────────────┴──────────────┐
                │                             │
                ▼                             ▼
       ┌─────────────────┐           ┌─────────────────┐
       │ Identity Service│           │ Catalog Service │
       │      :3001      │           │      :3002      │
       └─────────────────┘           └─────────────────┘
```

## Tecnologías

- Java 21
- Spring Boot 4.1.0
- Spring Cloud 2025.1.2
- Spring Cloud Gateway
- Spring WebFlux
- Spring Security WebFlux
- Maven
- JUnit 5

## Requisitos

Antes de ejecutar el proyecto se requiere:

- Java 21 o superior compatible
- Maven, o utilizar el Maven Wrapper incluido
- Identity Service ejecutándose en el puerto `3001` si se desean probar sus rutas
- Catalog Service ejecutándose en el puerto `3002` si se desean probar sus rutas

Comprobar Java:

```bash
java -version
```

## Configuración

La configuración local se encuentra en:

```text
src/main/resources/application.properties
```

Este archivo está excluido de Git para evitar subir configuraciones específicas del entorno.

El repositorio incluye una plantilla:

```text
src/main/resources/aplication-example.properties
```

> **Nota:** el archivo de ejemplo debería renombrarse a `application-example.properties` para mantener la nomenclatura correcta de Spring Boot.

Para preparar una configuración local:

```text
aplication-example.properties
        ↓
application.properties
```

Luego completar las URLs de los servicios:

```properties
spring.application.name=api-gateway

server.port=3000

shopai.services.identity=http://localhost:3001
shopai.services.catalog=http://localhost:3002
```

## Ejecución

### Windows

Utilizando Maven Wrapper:

```powershell
.\mvnw.cmd spring-boot:run
```

También puede utilizarse:

```powershell
.\mvnw.cmd clean package
.\mvnw.cmd spring-boot:run
```

### Linux / macOS

```bash
./mvnw spring-boot:run
```

Cuando el Gateway inicia correctamente, queda disponible en:

```text
http://localhost:3000
```

## Rutas

El Gateway actualmente define las siguientes rutas.

### Identity Service

#### Autenticación

```text
/api/v1/auth/**
```

Destino:

```text
http://localhost:3001
```

Ejemplo:

```text
POST http://localhost:3000/api/v1/auth/sign-in
```

El Gateway enruta la solicitud hacia:

```text
POST http://localhost:3001/api/v1/auth/sign-in
```

#### Usuarios

```text
/api/v1/user/**
```

Destino:

```text
http://localhost:3001
```

---

### Catalog Service

#### Categorías

```text
/api/v1/categories/**
```

Destino:

```text
http://localhost:3002
```

#### Productos

```text
/api/v1/products/**
```

Destino:

```text
http://localhost:3002
```

#### Dashboard

```text
/api/v1/dashboard/**
```

Destino:

```text
http://localhost:3002
```

## Header `x-platform`

El Gateway implementa un `GlobalFilter` denominado `PlatformFilter`.

Toda solicitud debe incluir el header:

```http
x-platform: WEB
```

o:

```http
x-platform: MOBILE
```

Los valores válidos son:

```text
WEB
MOBILE
```

Si el header no existe o está vacío, el Gateway responde con `400 Bad Request`.

Ejemplo:

```http
GET /api/v1/categories
Host: localhost:3000
x-platform: WEB
```

Este mecanismo permite identificar desde qué plataforma se origina la solicitud.

## Seguridad

El Gateway utiliza **Spring Security WebFlux**.

Actualmente la configuración:

- Deshabilita CSRF.
- Mantiene HTTP Basic disponible mediante la configuración actual.
- Deshabilita el formulario de login.
- Permite las solicitudes en el Gateway.

La autenticación y autorización de los recursos protegidos se delega a los microservicios correspondientes.

En particular, el Gateway no reemplaza la validación del JWT realizada por los microservicios.

## CORS

El Gateway configura CORS mediante `CorsWebFilter`.

Actualmente permite solicitudes desde:

```text
http://localhost:5173
```

Métodos permitidos:

```text
GET
POST
PUT
DELETE
```

También permite todos los headers y credenciales.

Esta configuración corresponde al entorno de desarrollo actual y debe revisarse antes de un despliegue productivo.

## Respuestas

El proyecto define una estructura común para respuestas:

```java
ApiResponse<T>
```

con los siguientes campos:

```text
code
status
message
data
```

Ejemplo:

```json
{
  "code": 200,
  "status": "Ok",
  "message": "Operación realizada correctamente",
  "data": {}
}
```

La clase `ApiResponseHelper` proporciona métodos para construir respuestas de estados frecuentes:

- `200 OK`
- `201 Created`
- `400 Bad Request`
- `401 Unauthorized`
- `403 Forbidden`
- `404 Not Found`
- `500 Internal Server Error`

## Manejo de errores

El Gateway cuenta con un `GlobalExceptionHandler` para centralizar el tratamiento de excepciones.

También existe `CustomError`, que representa errores de aplicación con:

```text
code
status
message
```

Esto permite mantener una estructura de error consistente.

Ejemplo:

```json
{
  "code": 400,
  "status": "Bad-Request",
  "message": "La plataforma especifica no es valida",
  "data": null
}
```

## Estructura del proyecto

```text
src/
├── main/
│   ├── java/
│   │   └── com/shop/ai/gateway/app/
│   │       ├── Application.java
│   │       │
│   │       ├── config/
│   │       │   ├── CorsConfig.java
│   │       │   ├── RouteConfig.java
│   │       │   └── SecurityConfig.java
│   │       │
│   │       ├── domain/
│   │       │   ├── common/
│   │       │   │   ├── ApiResponse.java
│   │       │   │   └── ApiResponseHelper.java
│   │       │   │
│   │       │   ├── enums/
│   │       │   │   └── Platform.java
│   │       │   │
│   │       │   └── errors/
│   │       │       └── CustomError.java
│   │       │
│   │       └── presentation/
│   │           ├── exceptions/
│   │           │   └── GlobalExceptionHandler.java
│   │           │
│   │           └── filters/
│   │               └── PlatformFilter.java
│   │
│   └── resources/
│       ├── application.properties
│       └── aplication-example.properties
│
└── test/
    └── java/
        └── com/shop/ai/gateway/
            └── ApplicationTests.java
```

## Enrutamiento

Las rutas están centralizadas en:

```text
RouteConfig.java
```

La configuración utiliza las propiedades:

```properties
shopai.services.identity
shopai.services.catalog
```

Esto evita tener las URLs de los microservicios directamente dentro del código.

Ejemplo:

```properties
shopai.services.identity=http://localhost:3001
shopai.services.catalog=http://localhost:3002
```

## Git

El proyecto utiliza `.gitignore` para excluir archivos generados y configuraciones locales.

Entre los elementos ignorados se encuentran:

```text
target/
.idea/
.vscode/
.settings/
.classpath
.project
src/main/resources/application.properties
```

El archivo `application.properties` no debe subirse al repositorio cuando contiene configuración específica de la máquina o del entorno.

La plantilla de configuración debe mantenerse versionada.

## Pruebas

El proyecto utiliza Spring Boot Test y JUnit 5.

Ejecutar las pruebas:

```powershell
.\mvnw.cmd test
```

## Construcción

Generar el artefacto:

```powershell
.\mvnw.cmd clean package
```

El resultado se genera dentro de:

```text
target/
```

Este directorio está excluido de Git.

## Estado actual

Actualmente el API Gateway proporciona:

- Punto único de entrada para los clientes de ShopAI.
- Enrutamiento hacia Identity Service.
- Enrutamiento hacia Catalog Service.
- Validación del header `x-platform`.
- Configuración CORS.
- Seguridad basada en Spring Security WebFlux.
- Estructura común de respuestas.
- Manejo global de excepciones.
- Configuración independiente de las URLs de los microservicios.

## Próximas evoluciones

Entre las evoluciones previstas para la arquitectura se encuentran:

- Integración completa con los mecanismos de autenticación y autorización de los microservicios.
- Configuración por perfiles y entornos.
- Centralización de variables de configuración para despliegues.
- Contenerización.
- Configuración para ambientes de desarrollo, staging y producción.
- Observabilidad y trazabilidad entre microservicios.

## Arquitectura ShopAI

El API Gateway forma parte de la arquitectura de microservicios de ShopAI.

```text
                         CLIENTES
                            │
              ┌─────────────┼─────────────┐
              │             │             │
           Web React    Mobile Flutter   Desktop
              │             │             │
              └─────────────┼─────────────┘
                            │
                            ▼
                    ┌───────────────┐
                    │ API Gateway   │
                    │     :3000     │
                    └───────┬───────┘
                            │
               ┌────────────┴────────────┐
               │                         │
               ▼                         ▼
        ┌───────────────┐        ┌───────────────┐
        │   Identity    │        │    Catalog    │
        │     :3001     │        │     :3002     │
        └───────────────┘        └───────────────┘
```

El Gateway actúa como punto de entrada y enrutamiento, mientras que cada microservicio mantiene la responsabilidad sobre su propia lógica de negocio y seguridad.

---

**ShopAI** — Plataforma de comercio electrónico basada en arquitectura de microservicios.
