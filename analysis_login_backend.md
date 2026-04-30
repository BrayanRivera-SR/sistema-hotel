# Informe de Análisis: Desconexión Frontend-Backend (login.html)

Este informe detalla las inconsistencias críticas en el archivo `login.html` y su falta de integración real con el sistema de seguridad de Spring Boot.

## 1. Deficiencias en la Lógica de Autenticación

### 1.1 Funciones de Login "Decorativas"
Las funciones `handleLogin()`, `handleRegister()` y `handleAdmin()` (líneas 656-699) son puramente visuales.
- **Problema:** Solo muestran un "Toast" de éxito pero **no realizan ninguna petición fetch** al endpoint `/auth/login`.
- **Impacto:** El sistema no valida credenciales ni autentica realmente a nadie.

### 1.2 Ausencia de Gestión de JWT
El backend utiliza Spring Security con JWT (visto en `AuthController.java`), pero el frontend no tiene lógica para:
- Recibir el token del backend.
- Almacenarlo (ej. `localStorage` o `sessionStorage`).
- Redirigir al usuario tras un login exitoso (ej. a `dashboard.html` o `index.html`).

## 2. Inconsistencia de Roles y Registro

### 2.1 Discrepancia en el Modelo de Usuario
El frontend presenta un "Portal de Huéspedes" con opción de "Registrarse".
- **Problema en el Backend:** El enum `RolUsuario` solo contempla `ADMIN` y `RECEPCIONISTA`. No existe un rol `HUÉSPED` o `CLIENTE` con acceso al sistema.
- **Problema en la API:** No existe un endpoint `/auth/register` en el backend para crear nuevos usuarios.

### 2.2 Tabs de Login vs Admin
El diseño separa "Iniciar Sesión" de "Admin" como flujos distintos.
- **Inconsistencia:** En una arquitectura limpia, ambos deberían usar el mismo endpoint de autenticación, diferenciándose únicamente por los permisos del token retornado. Separar los formularios duplica lógica innecesariamente.

## 3. Seguridad y OAuth2

### 3.1 Botón de Google Inoperante
El botón "Continuar con Google" (líneas 561-573) es solo un elemento visual.
- **Problema:** No hay integración con Google Identity Services ni manejo de flujos OAuth2 en el backend.

### 3.2 Protección de Rutas
No hay lógica que verifique si un usuario ya está logueado al entrar a `login.html` para redirigirlo fuera, ni lógica que impida el acceso a otras páginas si el token no existe.

## 4. Recomendaciones de Mejora

1.  **Implementar `login.js`**: Mover toda la lógica fuera del HTML y usar `fetch` para conectar con `POST /auth/login`.
2.  **Sincronizar Roles**: Decidir si los huéspedes tendrán acceso al sistema. Si es así, añadir el rol `GUEST` al backend y crear el endpoint de registro.
3.  **Gestión de Sesión**: Implementar un servicio de autenticación en el frontend que guarde el JWT y lo añada en los headers de peticiones futuras.
4.  **Redirección Dinámica**: Tras el login, verificar el rol en el token y redirigir al panel correspondiente (Admin o Portal de Huésped).

---
**Autor:** Antigravity AI  
**Fecha:** 27 de Abril, 2026
