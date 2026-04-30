# Informe de Análisis: Desconexión Frontend-Backend (rooms.html)

Este informe detalla las inconsistencias y errores críticos encontrados en el archivo `rooms.html` en relación con el backend desarrollado en Spring Boot.

## 1. Errores Críticos de Conectividad

### 1.1 URLs Hardcoded (Punto Final Absoluto)
En las funciones `cargarHabitaciones` (línea 1099) y `filterRooms` (línea 1120), se utiliza la URL absoluta `http://localhost:8080/habitaciones`.
- **Problema:** Esto causará errores de CORS si el frontend se sirve desde otro puerto y fallará en producción.
- **Solución:** Usar rutas relativas como `/habitaciones`.

### 1.2 Función `reservar()` Inexistente
El código generado dinámicamente en `filterRooms` (línea 1160) intenta llamar a una función `reservar(id)`:
```javascript
<button onclick="reservar(${room.id})" ... >
```
- **Problema:** Dicha función no está definida en ninguna parte del script. La función existente es `openModal(roomName, price)`, la cual no recibe el `ID` de la habitación necesario para el backend.

## 2. Inconsistencia en la Carga de Datos

### 2.1 Datos "Fake" vs Datos Reales
El archivo HTML contiene una gran cantidad de habitaciones "quemadas" (hardcoded) en el DOM (líneas 797-969).
- **Problema:** Estas habitaciones no están vinculadas al backend. Al filtrar o cargar datos reales, la estructura visual cambia drásticamente porque `filterRooms` inyecta un HTML diferente que no respeta las clases de diseño premium originales (como `.room-featured` o las categorías específicas).
- **Solución:** El contenedor debería estar vacío al inicio y llenarse mediante una función `init()` que llame al backend al cargar la página.

### 2.2 Desajuste Estético en el Renderizado Dinámico
El HTML inyectado en la línea 1144 usa clases como `.room-image-placeholder`, `.room-meta`, y `.status-pill`, las cuales **no tienen estilos definidos** en el bloque `<style>` del documento. Esto causará que las habitaciones cargadas del backend se vean sin formato o "rotas" en comparación con las de muestra.

## 3. Lógica de Negocio Desconectada

### 3.1 El Proceso de Reserva es "Decorativo"
La función `confirmReservation()` (línea 1084) solo genera un código aleatorio `#HAR-XXXXX` y muestra un mensaje de éxito.
- **Problema:** **No hay ninguna llamada API** (fetch POST) a `/reservas`. Los datos del cliente (Nombre, DNI, Email) y las fechas se pierden por completo.
- **Impacto:** No se crean registros en la base de datos de Spring Boot.

### 3.2 Gestión de Clientes (Cliente vs Reserva)
El backend requiere un `idCliente` en `CrearReservaRequest`.
- **Problema:** El formulario de `rooms.html` pide datos de un cliente nuevo. El frontend no tiene lógica para:
    1.  Verificar si el cliente ya existe (por DNI).
    2.  Crear el cliente primero a través de `ClienteController`.
    3.  Usar el ID retornado para crear la reserva.

## 4. Diferencias en el Modelo de Datos (DTO)

| Campo en Frontend | Campo en Backend (ReservaRequest) | Estado |
| :--- | :--- | :--- |
| `guestName`, `guestDni` | No existe (espera `idCliente`) | **Desconectado** |
| `modalCheckin` | `fechaInicio` | OK (formato ISO) |
| `modalCheckout` | `fechaFin` | OK (formato ISO) |
| `guestCount` | No existe en el DTO | **Sobra en UI** |
| `costoTotal` | Requerido por el Backend | **Falta en UI** |

## 5. Recomendaciones de Mejora

1.  **Sincronizar el Renderizado:** Unificar el diseño de las "cards" de habitaciones para que el JS genere el mismo HTML que el que está actualmente hardcoded.
2.  **Implementar el Flujo de Reserva Real:**
    *   Al confirmar, llamar a `POST /clientes` (si es nuevo) o buscarlo.
    *   Luego llamar a `POST /reservas` enviando el `idHabitacion`, `idCliente` y las fechas.
3.  **Carga Inicial:** Ejecutar `filterRooms('all')` automáticamente al hacer `window.onload`.
4.  **Validación de Disponibilidad:** Usar el endpoint `GET /habitaciones/disponibles` del backend para filtrar habitaciones que realmente estén libres en las fechas seleccionadas, en lugar de solo ocultar/mostrar elementos estáticos.

---
**Autor:** Antigravity AI  
**Fecha:** 27 de Abril, 2026
