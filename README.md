# Gym CRM (Spring MVC + Hibernate)

## Requisitos
- Java 17
- Maven 3.9+

## 1. Configurar contraseña de base de datos
Exporta la contraseña de Supabase en tu terminal:

```bash
export DB_PASSWORD="tu_password"
```

## 2. Ejecutar tests (H2 en memoria + cobertura JaCoCo)
```bash
mvn clean verify
```

## 3. Levantar la aplicación (Tomcat embebido en el puerto 8080)
```bash
mvn clean compile exec:java -Dexec.mainClass="config.Application"
```

> También puedes ejecutar directamente el método `main` de `src/main/java/config/Application.java` desde tu IDE configurando la variable de entorno `DB_PASSWORD`.

## 4. Probar la API con Swagger UI
Con la aplicación corriendo, abre en tu navegador:
- **Swagger UI**: `http://localhost:8080/swagger-ui`
- **OpenAPI Spec**: `http://localhost:8080/openapi.yaml`

> Los endpoints protegidos usan **HTTP Basic Auth**. En Swagger UI haz clic en **Authorize** e ingresa tu `username` y `password` una sola vez.

## 5. Cargar datos de prueba (opcional, una sola vez)
Ejecuta `db/seed/seed_demo.sql` en el **SQL Editor** de Supabase (o con `psql`). Es idempotente: aunque se ejecute varias veces, solo inserta los datos una vez.
