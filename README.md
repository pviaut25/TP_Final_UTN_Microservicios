# TP Final UTN — Ecosistema FinTech de Microservicios

**Diplomatura en Desarrollo de Software FinTech: IA y Microservicios — Clase 26**
**Tecnologías del proyecto:** Java 21, Spring Boot 4.1.0, Spring Cloud 2025.1.4, Maven, Spring Cloud Config, Eureka, OpenFeign, MySQL, Spring Security y JWT.

## 1. Objetivo y alcance

Implementar un ecosistema con `customer-service` y `product-service`, descubrimiento mediante Eureka y configuración centralizada mediante Config Server conectado a Git remoto. Se incorporaron, como mejoras adicionales para el portafolio, persistencia MySQL, autenticación JWT, autorización por roles, pruebas y resumen de cartera.

## 2. Arquitectura

```text
GitHub: https://github.com/pviaut25/utn-fintech-config
                    |
                    v
             Config Server :8888
                    |
        +-----------+------------+
        |           |            |
 Eureka :8761  Customer :8081  Product :8082
        ^           |            ^
        +-----------+------------+   (registro de servicios)
                    |            ^
                    +-- OpenFeign+

MySQL (Docker, puerto del host 3307; contenedor 3306)
  ├── fintech_customers
  └── fintech_products
```

- **Config Server:** obtiene archivos YAML desde el repositorio Git remoto.
- **Eureka Server:** permite registrar y descubrir `customer-service` y `product-service`.
- **Customer Service:** crea, consulta y actualiza clientes; autentica usuarios; consulta productos y calcula un resumen por tipo mediante OpenFeign.
- **Product Service:** crea productos financieros validando que el cliente exista en customer-service mediante Feign (con JWT ADMIN), y consulta productos por `customerId` con control de propietario.
- **MySQL:** almacena clientes, usuarios y productos en bases separadas.

## 3. Estructura del repositorio

```text
config-server/
eureka-server/
customer-service/
product-service/
mysql-init/
.github/workflows/
docker-compose.yml
.env.example
.gitignore
README.md
```

Las plantillas YAML se mantienen en un repositorio de configuración independiente: **[utn-fintech-config](https://github.com/pviaut25/utn-fintech-config)**. No se requieren archivos YAML duplicados en este repositorio para la ejecución si el Config Server apunta correctamente al remoto.

## 4. Requisitos

- JDK 21 e IntelliJ IDEA con integración Maven (o Maven instalado en el sistema).
- Docker Desktop con Docker Compose.
- Git y acceso al repositorio remoto de configuración.
- Puertos 8888, 8761, 8082 y 8081 disponibles; MySQL expuesto en el host por 3307 en esta instalación.

## 5. Configuración segura

1. Copiar `.env.example` como `.env` y completar **localmente** los valores requeridos. Nunca subir `.env` ni claves JWT o contraseñas reales.
2. Configurar `MYSQL_USER`, `MYSQL_PASSWORD`, `MYSQL_ROOT_PASSWORD`, `JWT_SECRET`, `ADMIN_USERNAME`, `ADMIN_PASSWORD` y `CONFIG_GIT_URI` según corresponda. `JWT_SECRET` debe ser una clave aleatoria robusta (al menos 32 bytes).
3. En Windows, **IntelliJ no importa automáticamente** el `.env` raíz a las configuraciones Run/Debug: agregar las variables necesarias en **Run → Edit Configurations → Environment variables** para cada aplicación.
4. El Config Server debe usar la URL del remoto: `https://github.com/pviaut25/utn-fintech-config.git`. No colocar credenciales reales en los YAML remotos.
5. Para ejecutar los servicios Java desde IntelliJ contra Docker, utilizar las URLs de MySQL con `localhost:3307` (`CUSTOMER_DB_URL` y `PRODUCT_DB_URL`, si se utilizan como variables de entorno).

> El archivo `.env.example` debe contener exclusivamente marcadores de ejemplo, nunca secretos reales. Si MySQL ya fue inicializado con otra contraseña, cambiar `.env` no modifica automáticamente las credenciales guardadas en el volumen de Docker.

**Importante sobre Config Server remoto:** verificar que el repositorio `utn-fintech-config` contenga los YAML actualizados y las URLs de Eureka configurables. Las copias locales de referencia, si existen, no sustituyen al remoto. El archivo remoto `product-service.yml` debe incluir `app.jwt.secret: ${JWT_SECRET}`. Ambas aplicaciones deben recibir el **mismo** `JWT_SECRET` desde sus variables de entorno.

**Variables de entorno en IntelliJ:** `MYSQL_PASSWORD` en Customer y Product; `JWT_SECRET` en ambos; `ADMIN_PASSWORD` en Customer. Para usar un Eureka distinto del local, configurar `EUREKA_URL` (URL completa terminada en `/eureka/`). Para Docker, configurar las URLs de base de datos según la red. El archivo `.env` contiene secretos y no se distribuye ni se versiona.

## 6. Ejecución local

Desde la carpeta raíz, iniciar MySQL:

```powershell
docker compose --env-file .env up -d mysql
docker compose ps
```

En IntelliJ, iniciar las aplicaciones **en este orden**, esperando a que cada una termine de arrancar:

1. `ConfigServerApplication` — `http://localhost:8888`
2. `EurekaServerApplication` — `http://localhost:8761`
3. `ProductServiceApplication` — `http://localhost:8082`
4. `CustomerServiceApplication` — `http://localhost:8081`

Verificar `http://localhost:8888/customer-service/default` y el dashboard `http://localhost:8761`: deben aparecer `CUSTOMER-SERVICE` y `PRODUCT-SERVICE` en estado `UP`.

### Docker Compose completo

Antes de iniciar, verificar los YAML del repositorio remoto de configuración (rama main), conservando los secretos como referencias a variables. Copiar `.env.example` a `.env`, completar credenciales reales y URL Git. El usuario MySQL del Compose es `fintech`, coherente con el SQL de inicialización. Detener las aplicaciones IntelliJ para liberar los puertos. No eliminar volúmenes existentes.

```powershell
docker compose config --quiet
docker compose up -d --build
docker compose ps
docker compose logs -f customer-service product-service
```

Esperar el registro de ambos servicios en http://localhost:8761 antes de probar Feign. Para volver a IntelliJ: `docker compose down` (sin `-v`), luego `docker compose up -d mysql`.

## 7. API REST

| Servicio | Método | Ruta | Descripción |
|---|---|---|---|
| Customer | POST | `/auth/login` | Autenticación y emisión de JWT |
| Customer | GET | `/customers` | Listar clientes (ADMIN) |
| Customer | POST | `/customers` | Crear cliente (ADMIN) |
| Customer | GET | `/customers/{id}` | Consultar cliente con autorización por propietario |
| Customer | PUT | `/customers/{id}` | Actualizar cliente (ADMIN) |
| Customer | GET | `/customers/{id}/products` | Consultar productos a través de OpenFeign |
| Customer | GET | `/customers/{id}/portfolio-summary` | Resumen de productos por tipo |
| Customer | POST | `/admin/users` | Administración de usuarios (ADMIN) |
| Product | POST | `/products` | Crear producto (ADMIN; valida cliente existente mediante Feign) |
| Product | PUT | `/products/{id}` | Actualizar producto (ADMIN) |
| Product | PATCH | `/products/{id}` | Actualizar parcialmente (ADMIN) |
| Product | GET | `/products/customer/{customerId}` | Consultar productos (ADMIN o USER propietario) |

**Nota:** las rutas protegidas de ambos servicios requieren `Authorization: Bearer <TOKEN>`. El listado general de clientes es exclusivo de ADMIN; Product Service consulta productos por cliente, no mediante un listado general.

### Ejemplos de solicitudes

**Login** — `POST http://localhost:8081/auth/login`:

```json
{"username":"admin","password":"TU_PASSWORD_ADMIN"}
```

**Crear cliente** — `POST http://localhost:8081/customers` con token ADMIN:

```json
{"name":"Juan Perez","document":"30123456","email":"juan.perez@example.com","balance":150000.00}
```

**Crear producto** — `POST http://localhost:8082/products` con token ADMIN:

```json
{"customerId":1,"name":"Caja de Ahorro","type":"SAVINGS","amount":25000.00}
```

**Consultar integración:** `GET http://localhost:8081/customers/1/products` con token JWT.
**Consultar resumen:** `GET http://localhost:8081/customers/1/portfolio-summary` con token JWT.

Para crear usuarios `USER`, verificar el contrato real de `UserAdminController` y asociar el `customerId` correcto; no reutilizar identificadores de otros clientes.

**Contrato de creación de producto:** `POST /products` recibe `{ "customerId": 1, "name": "Caja de Ahorro", "type": "SAVINGS", "amount": 25000.00 }`, exige un JWT ADMIN y consulta `GET /customers/1` por Feign. Devuelve 201 si se creó; 400 para payload inválido; 404 si el cliente no existe; 502 si la validación devuelve una respuesta inconsistente o es rechazada por autorización; 503 si customer-service falla.

### Actualización de productos (ADMIN)

`PUT /products/{id}` reemplaza nombre, tipo y monto; los tres son obligatorios.
`PATCH /products/{id}` modifica solo campos no nulos; omitir o enviar null conserva el valor.
El propietario `customerId` es inmutable y no forma parte de estos DTO. Respuestas: 200, 400 (datos inválidos), 401 (sin JWT válido), 403 (sin rol ADMIN), 404 (producto inexistente).

Con `$auth` obtenido mediante login, preparar los encabezados. El ID de ejemplo debe corresponder a un producto existente.

```powershell
$headers = @{Authorization="Bearer $($auth.accessToken)"}
Invoke-RestMethod -Uri 'http://localhost:8082/products/1' -Method PUT -Headers $headers -ContentType 'application/json' -Body (@{name='Caja de Ahorro';type='SAVINGS';amount=25000} | ConvertTo-Json)
Invoke-RestMethod -Uri 'http://localhost:8082/products/1' -Method PATCH -Headers $headers -ContentType 'application/json' -Body (@{amount=26000} | ConvertTo-Json)
```

## 8. Seguridad, persistencia y validación

- Customer Service utiliza Spring Security, JWT firmado con HS256 y roles `ADMIN` / `USER`.
- El acceso a clientes individuales está protegido mediante `@PreAuthorize` y `CustomerAccess`.
- Se utilizan DTOs con validaciones Jakarta, `BigDecimal` para importes, mapeadores entidad/DTO y manejo centralizado de excepciones.
- MySQL se utiliza en ejecución local; las pruebas de repositorio utilizan H2.
- Product Service valida JWT HS256 y aplica autorización ADMIN/USER con control de propietario mediante `ProductAccess`. Ambos servicios deben compartir el secreto JWT. Para producción serían necesarios HTTPS, protección de comunicación interna, gestión de secretos y migraciones de base de datos.

## 9. Diseño y principios SOLID

- **SRP:** controllers para HTTP, servicios para casos de uso, mapeadores para conversiones y `ByProductTypeAggregation` para agregar importes.
- **OCP:** `PortfolioAggregation` define un contrato para nuevas estrategias de agregación.
- **LSP:** los contratos permiten implementaciones sustituibles sin introducir herencia artificial.
- **ISP:** interfaces enfocadas como `CustomerProducts`, `CustomerMapping` y `ProductMapping`.
- **DIP:** `PortfolioService` depende de contratos y no de implementaciones concretas.

La revisión SOLID también ajustó pruebas para simular `FeignException.ServiceUnavailable` y ubicó `CustomerAccessTest` bajo `src/test`.

El resumen de cartera agrega importes nominales por tipo de producto; **no debe interpretarse como patrimonio neto ni como asesoramiento financiero**.

## 10. Pruebas realizadas

En la instalación local se verificó:

- `BUILD SUCCESS` con Maven desde IntelliJ en los cuatro módulos.
- Inicio de Config Server y lectura del repositorio Git remoto.
- Registro `UP` de Customer Service y Product Service en Eureka.
- Login de administrador con emisión de JWT.
- Alta de cliente y consulta por ID.
- Alta de producto y consulta directa desde Product Service.
- Consulta del mismo producto desde Customer Service mediante OpenFeign.
- Consulta del resumen de cartera.

**Alcance de la verificación:** estas son pruebas manuales reportadas durante la preparación del trabajo y ejecuciones Maven realizadas localmente. No implican auditoría de producción ni cobertura total de todos los casos de error y roles.

Para repetir Maven: en IntelliJ, abrir **View → Tool Windows → Maven** y ejecutar **Lifecycle → verify** en cada módulo. Alternativamente, si Maven está instalado en la terminal, ejecutar `mvn clean verify` dentro de cada subproyecto.

**Pruebas locales recomendadas (PowerShell):** ejecutar `mvn verify` dentro de `customer-service` y `product-service`; levantar Config Server, Eureka, Product y Customer; verificar en Eureka ambos servicios UP; probar login, GET /customers/1/products, POST /products con ADMIN y cliente existente/inexistente; GET /products/customer/1 sin token (401), con ADMIN (200) y con USER del mismo/otro cliente (200/403).

**Límite de verificación:** el funcionamiento end-to-end requiere MySQL, Eureka y el repositorio remoto de configuración. No equivale a las pruebas unitarias de Maven.

## 11. Entrega y revisión de IA

La consigna de la Clase 26 solicita un enlace al repositorio Git con los cuatro proyectos y **una revisión del código por el asistente de IA de la plataforma Git seleccionada**, aplicando observaciones pertinentes.

**Repositorio principal:** [TP_Final_UTN_Microservicios](https://github.com/pviaut25/TP_Final_UTN_Microservicios).

Se realizó una primera revisión con GitHub Copilot y se incorporaron las observaciones pertinentes en el commit `abdfab1`, integrado y publicado en `main`. La segunda revisión está pendiente.

**Requerido para la nota:** `customer-service` y `product-service` REST; registro en Eureka; Feign para consultar productos; Config Server con Git remoto; DTO, mapeadores, manejo de excepciones y documentación.

**Mejoras incorporadas:** protección JWT de product-service; autorización ADMIN/USER por `customerId` con comparación numérica; POST exclusivo ADMIN; verificación de existencia del cliente por Feign antes de guardar un producto; respuestas ProblemDetail 400, 404, 502 y 503 según el error; URLs de Eureka configurables; secreto JWT obligatorio y pruebas adicionales.

**Fecha límite indicada por la consigna:** 30 de noviembre de 2026.

## 12. Integración continua

GitHub Actions ejecuta Maven verify con Java 21 para los cuatro módulos en cada push y pull request; publica los informes Surefire disponibles. Los tests usan configuración de prueba y no necesitan credenciales reales. El workflow no sustituye la prueba manual de integración. El 28 de noviembre de 2026 se completó `clean verify` en los cuatro módulos y GitHub Actions finalizó correctamente sus cuatro trabajos. También se construyeron las cuatro imágenes Docker y se verificó el arranque del entorno y el registro de ambos servicios en Eureka.

## 13. Cobertura de código (JaCoCo)

Los módulos `customer-service` y `product-service` incluyen JaCoCo 0.8.14, compatible con Java 21. Maven instrumenta el código durante los tests y genera informes HTML, XML y CSV en la fase `verify`. Desde la raíz del proyecto, ejecutar en PowerShell:

```powershell
mvn -f customer-service/pom.xml clean verify
mvn -f product-service/pom.xml clean verify
```

Abrir los informes HTML:

```powershell
Invoke-Item customer-service/target/site/jacoco/index.html
Invoke-Item product-service/target/site/jacoco/index.html
```

Los informes muestran cobertura de instrucciones, líneas, ramas, métodos y clases. GitHub Actions publica los artefactos `coverage-customer-service` y `coverage-product-service` cuando existen informes. No se impone un umbral mínimo: la cobertura es informativa y no sustituye las pruebas funcionales ni end-to-end. Los porcentajes de cobertura no se consignan aquí porque no se han verificado los informes generados.
