# API Model Generator

Generador de modelos Java a partir de una URL que devuelve JSON.

Este proyecto expone una API REST con Spring Boot que:
- consume un endpoint remoto con JSON,
- analiza la estructura del JSON,
- genera clases Java (con `@JsonProperty` cuando aplica),
- devuelve el resultado como JSON o como archivo `.zip` descargable.

## Stack

- Java 21
- Spring Boot 3.4.5
- Maven
- Jackson

## Arquitectura (SRP)

El flujo principal esta dividido por responsabilidad:

- `ModelGeneratorController`: expone endpoints HTTP.
- `ModelGeneratorService`: orquesta el caso de uso.
- `JsonFetcher`: obtiene el JSON remoto.
- `JsonModelAnalyzer`: infiere tipos y estructura de clases.
- `JavaClassRenderer`: renderiza el codigo fuente Java.
- `GeneratorResponse`: DTO de salida.

## Endpoints

Base path: `/api`

### 1) Generar modelos como JSON

`GET /api/generate?url={url-encoded}`

Respuesta exitosa (`200 OK`):

```json
{
  "rootClass": "Users",
  "classes": {
    "Users": "public class Users { ... }",
    "Address": "public class Address { ... }"
  },
  "totalClasses": 2,
  "error": null
}
```

Errores comunes:
- `400 Bad Request`: falta `url`.
- `422 Unprocessable Entity`: fallo al consumir o analizar JSON.

### 2) Descargar modelos listos en ZIP

`GET /api/generate/download?url={url-encoded}`

Respuesta exitosa (`200 OK`):
- `Content-Type: application/zip`
- `Content-Disposition: attachment; filename="<Root>-models.zip"`

Cada entrada del zip es un archivo `.java`.

## Ejecutar en local

### Requisitos

- JDK 21
- Maven 3.9+

### Levantar la app

```powershell
mvn spring-boot:run
```

Servidor por defecto:

- `http://localhost:8080`

## Pruebas rapidas

### Generar como JSON

```powershell
curl "http://localhost:8080/api/generate?url=https%3A%2F%2Fjsonplaceholder.typicode.com%2Fusers%2F1"
```

### Descargar ZIP

```powershell
curl -L "http://localhost:8080/api/generate/download?url=https%3A%2F%2Fjsonplaceholder.typicode.com%2Fusers%2F1" -o models.zip
```

## Estructura del proyecto

```text
src/main/java/com/modelgen/
  controller/
    ModelGeneratorController.java
  model/
    GeneratorResponse.java
  service/
    ModelGeneratorService.java
    analyzer/
      FieldDef.java
      JsonModelAnalyzer.java
    fetcher/
      JsonFetcher.java
    generator/
      JavaClassRenderer.java
  utils/
    NameUtils.java
```

## Notas de tipado

El analizador usa wrappers para escalares JSON:
- `Boolean`, `Integer`, `Double`, `String`, `Object`

Esto ayuda cuando un campo puede venir nulo o ausente.

## Licencia

MIT. Ver `LICENSE`.
