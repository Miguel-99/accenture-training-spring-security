# API de Gestión de Libros  

Una aplicación Spring Boot 3 que demuestra cómo construir un sistema **seguro** de gestión de libros utilizando:

* Spring Web (API REST)
* Spring Security
* Spring Authorization Server (flujo OAuth2 **Authorization Code**)
* Spring Resource Server (validación JWT)
* Almacenamiento de datos en memoria

El proyecto cumple con los siguientes requisitos funcionales y de seguridad:

| Categoría | Requisito |
|-----------|-----------|
| **Funcional** | • **POST /book** – crear un libro<br>• **DELETE /book/{id}** – eliminar un libro<br>• **GET /book/title/{title}** – buscar un libro por título<br>• **GET /book/author/{author}** – listar libros por autor |
| **Seguridad** | • Servidor de Autorización OAuth2 con flujo **Authorization Code**<br>• JWTs personalizados que contienen claims estándar _y_ un claim personalizado `categorias` (lista de categorías que el usuario puede leer/escribir)<br>• **Roles / scopes**<br> • `ADMIN` → `libros.read`, `libros.write`<br> • `CLIENT` → `libros.read`<br>• Autorización a nivel de categoría aplicada dentro del controlador |

---

## Para probar esta api

### Prerrequisitos

* **Java 17** (o superior)
* **Maven 3.9+**

### Ejecutar la aplicación

```bash
mvn spring-boot:run
```
La aplicación inicia en `http://localhost:8080` y precarga **3 libros de demostración** (ver log de consola).

---

## Usuarios y Clientes Integrados

| Usuario | Contraseña | Rol     | Categorías permitidas (claim JWT) |
|---------|------------|---------|-----------------------------------|
| `admin` | `password` | `ADMIN` | `Fiction`, `Non-Fiction`, `Science` |
| `client`| `password` | `CLIENT`| `Fiction` |

Cliente OAuth2 confidencial:

| Client ID | Client Secret | URI de Redirección |
|-----------|---------------|-------------------|
| `client`  | `secret`      | `http://127.0.0.1:8080/login/oauth2/code/client-oidc` |

---

## Obtener un Token de Acceso con Postman

1. **Crear una nueva petición** y abrir la pestaña **Authorization**.
2. Elegir **OAuth 2.0** y hacer clic en **Get New Access Token**.
3. Completar los campos:
   * **Token Name:** cualquier nombre (ej. *Books*)
   * **Grant Type:** **Authorization Code**
   * **Callback URL:** `http://127.0.0.1:8080/login/oauth2/code/client-oidc`
   * **Auth URL:** `http://localhost:8080/oauth2/authorize`
   * **Access Token URL:** `http://localhost:8080/oauth2/token`
   * **Client ID / Secret:** `client` / `secret`
   * **Scope:** `libros.read libros.write` *(o solo `libros.read` para el rol CLIENT)*
   * **Client Authentication:** *Send as Basic Auth header*
4. Hacer clic en **Get New Access Token** → aparece una ventana de login. Iniciar sesión con `admin`/`password` o `client`/`password` y **autorizar**.
5. Postman muestra el JWT; hacer clic en **Use Token**. Todas las peticiones en esta pestaña ahora enviarán `Authorization: Bearer <token>`.
6. Si se quiere crear otra pestaña/request usamos como Authorization Oauth2.0 el token generado en los pasos anteriores
---

## Algunos endpoints de ejemplo

### Listar libros por autor
> GET http://localhost:8080/book/author/George%20Orwell

### Crear un libro (solo ADMIN) 
> POST http://localhost:8080/book
```json
{
   "title": "Nuevo Libro",
   "author": "Autor Ejemplo",
   "pages": 300,
   "category": "Fiction",
   "content": "Contenido del libro..."
}
```

---

## Cómo Funciona la Seguridad por Categorías

1. Cada JWT incluye un claim personalizado `categorias` seteado en `SecurityConfig`.
2. Los endpoints están protegidos con scopes (`libros.read` / `libros.write`).
3. El controlador valida que la categoría del libro solicitado esté incluida en el claim `categorias` del usuario – de lo contrario se devuelve un **403 Forbidden**.

---

## Datos de Ejemplo Precargados

| Título | Autor | Categoría |
|--------|-------|-----------|
| El Quijote | Miguel de Cervantes | Fiction |
| El arte de la guerra | Sun Tzu | Non-Fiction |
| Breve historia del tiempo | Stephen Hawking | Science |

