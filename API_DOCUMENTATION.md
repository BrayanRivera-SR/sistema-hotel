# Documentación de la API - Sistema de Reservas de Hotel

Esta documentación proporciona los detalles técnicos de los endpoints principales para la gestión de habitaciones, clientes y reservas.

---

## 1. Gestión de Habitaciones

### Listar Habitaciones
Obtiene una lista de todas las habitaciones registradas.

- **Método:** `GET`
- **Ruta:** `/habitaciones`
- **Respuesta Exitosa (200 OK):**
  ```json
  [
    {
      "id": 1,
      "numero": "101",
      "tipo": "Simple",
      "precio": 50.0,
      "disponible": true
    },
    {
      "id": 2,
      "numero": "202",
      "tipo": "Doble",
      "precio": 85.0,
      "disponible": false
    }
  ]
  ```

### Buscar Habitación por ID
Obtiene los detalles de una habitación específica mediante su identificador único.

- **Método:** `GET`
- **Ruta:** `/habitaciones/{id}`
- **Respuesta Exitosa (200 OK):**
  ```json
  {
    "id": 1,
    "numero": "101",
    "tipo": "Simple",
    "precio": 50.0,
    "disponible": true
  }
  ```
- **Posibles Errores:**
  - `404 Not Found`: Si el ID especificado no existe en el sistema.

### Crear Habitación
Registra una nueva habitación en el inventario.

- **Método:** `POST`
- **Ruta:** `/habitaciones`
- **Cuerpo de la Petición (JSON):**
  ```json
  {
    "numero": "303",
    "tipo": "Suite",
    "precio": 150.0,
    "disponible": true
  }
  ```
- **Respuesta Exitosa (200 OK / 201 Created):**
  ```json
  {
    "id": 3,
    "numero": "303",
    "tipo": "Suite",
    "precio": 150.0,
    "disponible": true
  }
  ```
- **Posibles Errores:**
  - `400 Bad Request`: Si los datos enviados son inválidos o faltan campos obligatorios.

---

## 2. Gestión de Clientes

### Registro de Cliente
Registra un nuevo cliente en el sistema.

- **Método:** `POST`
- **Ruta:** `/clientes`
- **Cuerpo de la Petición (JSON):**
  ```json
  {
    "nombre": "Juan Pérez",
    "email": "juan.perez@email.com"
  }
  ```
- **Respuesta Exitosa (200 OK / 201 Created):**
  ```json
  {
    "id": 1,
    "nombre": "Juan Pérez",
    "email": "juan.perez@email.com"
  }
  ```
- **Posibles Errores:**
  - `400 Bad Request`: Si el formato del correo es inválido o el nombre está vacío.

---

## 3. Gestión de Reservas

### Crear Reserva
Crea una nueva reserva asociada a un cliente y una habitación específica.

- **Método:** `POST`
- **Ruta:** `/reservas`
- **Cuerpo de la Petición (JSON - ReservaDTO):**
  ```json
  {
    "clienteId": 1,
    "habitacionId": 5,
    "fechaInicio": "2026-05-10",
    "fechaFin": "2026-05-15"
  }
  ```
- **Respuesta Exitosa (200 OK / 201 Created):**
  ```json
  {
    "id": 1,
    "clienteId": 1,
    "habitacionId": 5,
    "fechaInicio": "2026-05-10",
    "fechaFin": "2026-05-15"
  }
  ```
- **Posibles Errores:**
  - `400 Bad Request`: Si el cliente o la habitación no existen, o si las fechas son inválidas (ej. fecha fin anterior a fecha inicio).
  - `404 Not Found`: Si alguna de las entidades relacionadas no se encuentra.

### Listar Reservas
Obtiene el historial completo de reservas registradas.

- **Método:** `GET`
- **Ruta:** `/reservas`
- **Respuesta Exitosa (200 OK):**
  ```json
  [
    {
      "id": 1,
      "clienteId": 1,
      "habitacionId": 5,
      "fechaInicio": "2026-05-10",
      "fechaFin": "2026-05-15"
    }
  ]
  ```
