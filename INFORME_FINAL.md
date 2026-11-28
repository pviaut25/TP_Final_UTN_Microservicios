# Informe final de evidencias técnicas — UTN

**Diplomatura en Desarrollo de Software FinTech: IA y Microservicios — Clase 26**  
Fecha de validación: 28/11/2026. Fecha límite: 30/11/2026.

## 1. Repositorios y versión auditada

- [Proyecto principal](https://github.com/pviaut25/TP_Final_UTN_Microservicios), rama `main`, commit auditado `33178608dbef429e85759284436530e961c0e8ef`.
- [Configuración remota](https://github.com/pviaut25/utn-fintech-config), commit auditado `f32d70285fc22e6fe74130deacf1896092abccb7`.
- [Ejecución de GitHub Actions](https://github.com/pviaut25/TP_Final_UTN_Microservicios/actions/runs/46169315854): exitosa según la revisión de Copilot.

## 2. Criterios de evaluación de la consigna

| Criterio | Evidencia |
|---|---|
| Integración técnica | Ambos servicios registrados UP en Eureka; consulta de productos mediante Customer Service con HTTP 200 y tres productos del cliente autenticado. |
| Gestión de configuración | Config Server conectado a Git remoto; endpoints de configuración de ambos servicios respondieron HTTP 200. |
| Diseño y buenas prácticas | Capas, DTO, mapeadores y manejo de excepciones inspeccionados por Copilot. |
| Funcionalidad | Tests automatizados y comprobaciones HTTP locales satisfactorias en los escenarios registrados. No constituye una prueba exhaustiva de todos los endpoints. |
| Documentación | README actualizado y publicado en el commit auditado. |

Los cuatro opcionales de portafolio (sin incidencia en la nota según la consigna) están implementados: MySQL, roles ADMIN/USER en Customer Service, login JWT y tests de repositorios y servicios.

## 3. Compilación y despliegue

Se informó ejecución satisfactoria de Maven `clean verify` para los cuatro módulos: customer-service, product-service, Eureka Server y Config Server. CI exitosa. Docker Compose validado, imágenes construidas y cinco contenedores iniciados (incluido MySQL). MySQL, Eureka y Config Server presentaron estado healthy; Customer y Product estaban UP, sin healthcheck propio. Ambos servicios figuraron UP en Eureka.

## 4. Tests automatizados

Resultados de los informes Surefire locales:

| Módulo | Tests | Fallos | Errores | Omitidos |
|---|---:|---:|---:|---:|
| Customer Service | 13 | 0 | 0 | 0 |
| Product Service | 14 | 0 | 0 | 0 |
| Total | 27 | 0 | 0 | 0 |

Nueve clases de prueba. Escenarios: persistencia, creación y actualización, duplicados, recursos inexistentes, titularidad, JWT, validación de clientes, manejo de fallos Feign simulados y agregación de cartera.

## 5. Cobertura JaCoCo

| Métrica | Customer | Product | Consolidada |
|---|---:|---:|---:|
| Instrucciones | 68,34 % | 76,74 % | 71,51 % |
| Ramas | 32,00 % | 52,94 % | 40,48 % |
| Líneas | 72,73 % | 76,86 % | 74,29 % |
| Complejidad | 59,13 % | 68,00 % | 62,63 % |
| Métodos | 72,22 % | 81,03 % | 75,68 % |
| Clases | 92,59 % | 100,00 % | 95,45 % |

Cobertura consolidada calculada por suma de contadores: 237/319 líneas, 34/84 ramas, 1255/1755 instrucciones. La consigna no fija un mínimo de cobertura. Los porcentajes no equivalen a garantía de ausencia de defectos.

## 6. Evidencias HTTP manuales

| Escenario | Resultado observado |
|---|---|
| JWT inválido en Customer y Product | 401 en ambos |
| Sin JWT en Customer y Product | 401 en ambos |
| JWT con firma modificada en Customer y Product | 401 en ambos |
| JWT ADMIN original vigente en Customer y Product | 200 en ambos |
| JWT ADMIN vencido al crear usuario | 401; vencimiento comprobado |
| Creación de USER con contraseña de seis caracteres | 400 |
| Creación de USER con contraseña válida | Usuario creado, ID 3 |
| Login USER | Token obtenido |
| USER: GET /customers | 403 |
| USER: GET /customers/1 | 200 |
| USER: GET /customers/2 | 403 |
| USER: GET /products/customer/1 | 200 |
| USER: GET /products/customer/2 | 403 |
| USER: GET /customers/1/products | 200; tres productos |

El último escenario devolvió tres productos SAVINGS del cliente 1, con importes 25000,00; 15000,00 y 30000,00 (total 70000,00). Aporta evidencia funcional de la integración Customer → Product mediante Feign y propagación de autenticación. No se capturó una traza interna del encabezado JWT.

## 7. Revisión de código asistida por IA

La revisión final de Copilot emitió el dictamen **APTO PARA ENTREGA CON OBSERVACIONES NO BLOQUEANTES**, sin correcciones imprescindibles. De los veinte puntos de seguimiento: 13 resueltos, 5 parciales, 1 opcional y 1 no aplicable. Se incorporaron mejoras de seguridad, validación, integración, despliegue, CI, pruebas y documentación. La revisión fue estática; las comprobaciones locales posteriores aportan evidencia adicional de ejecución, sin modificar el código auditado.

## 8. Limitaciones y mejoras futuras

- Normalización de tipos de producto y posible enum; alineación de variables Eureka; uniformidad de respuestas 401/403 y documentación de códigos HTTP.
- Healthchecks de Customer y Product, precisión monetaria JPA explícita y mayor cobertura de ramas.
- Automatización end-to-end y escaneo de dependencias; no se efectuó una auditoría exhaustiva de vulnerabilidades ni del historial de secretos.
- Se creó un usuario adicional de prueba en MySQL; no se modificó código durante las comprobaciones finales.
- Este informe resume resultados comunicados durante la sesión, no sustituye los informes originales Surefire/JaCoCo ni una auditoría independiente. No se incluyen credenciales ni tokens.

## 9. Conclusión

Proyecto apto para entrega académica según la revisión de Copilot y las evidencias disponibles, sin defectos bloqueantes identificados. Se recomienda conservar la versión funcional, verificar el estado final de Git y presentar el enlace del repositorio principal conforme a la consigna.

Fuentes: consigna oficial Clase 26 (páginas 1–3), auditoría final de Copilot, README actualizado y salidas locales de Maven, Docker, Surefire, JaCoCo y PowerShell registradas durante la validación del 28/11/2026.
