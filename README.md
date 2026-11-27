<<<<<<< HEAD
# Asistencia-API - CCA V3

Proyecto inicial adaptado a la base `sistema_asistencia_cca_v3`.

## Requisitos
- Java 21
- MySQL 8.0+

## Configurar conexión
Definir estas variables de entorno antes de ejecutar:
- `DB_URL` (opcional; por defecto `jdbc:mysql://localhost:3306/sistema_asistencia_cca_v3`)
- `DB_USERNAME` (por defecto `root`)
- `DB_PASSWORD` (contraseña del usuario MySQL)

La propiedad `ddl-auto: validate` verifica el mapeo y no crea ni modifica tablas.

## Ejecutar
Windows:
```bat
mvnw.cmd spring-boot:run
```

## Endpoints iniciales
- `GET http://localhost:8080/api/roles`
- `GET http://localhost:8080/api/usuarios`
- `GET http://localhost:8080/api/usuarios/1`
- `POST http://localhost:8080/api/usuarios`

El POST recibe `nombres`, `apellidos`, `dui`, `correo`, `telefono`, `password` y `rolId`.
Las respuestas nunca incluyen `password_hash`.

La seguridad de endpoints está abierta temporalmente para pruebas; se debe implementar autenticación antes de publicar la API.
=======
# ApiHorasSocialesCCA
Proyecto designado a logica de negocio para sistema de control de asistencia de centro educativo conectado con MYSQL y SpringBoot, validacion JWT y manejo de excepciones
>>>>>>> 083f2b58fb8764846542ed50e669025480ebe05d
