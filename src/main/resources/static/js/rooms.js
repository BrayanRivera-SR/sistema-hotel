/**
 * rooms.js - Gestión de Habitaciones y Reservas
 * Enfoque: JavaScript Vanilla (ES6+), Consumo de APIs Spring Boot
 */

const API_BASE_URL = ''; // Usamos rutas relativas para evitar problemas de CORS y entorno

// Estado Global
let allRooms = [];
let selectedRoomId = null;

/**
 * Inicialización de la página
 */
document.addEventListener('DOMContentLoaded', () => {
    init();
});

async function init() {
    await loadRooms();
    setupEventListeners();
}

/**
 * Carga habitaciones desde el Backend
 */
async function loadRooms() {
    const container = document.querySelector('.rooms-grid-small');
    const featuredContainer = document.querySelector('.rooms-section');

    // Estado de carga (Loading)
    container.innerHTML = '<div class="loading">Cargando habitaciones...</div>';

    try {
        const response = await fetch(`${API_BASE_URL}/habitaciones`, {
            headers: {
                'Authorization': `Bearer ${AuthService.getToken() || ''}`
            }
        });
        if (!response.ok) throw new Error('Error al obtener habitaciones');

        allRooms = await response.json();

        renderRooms(allRooms);
    } catch (error) {
        console.error('Error:', error);
        container.innerHTML = `<div class="error-msg">No se pudieron cargar las habitaciones. Intente más tarde.</div>`;
    }
}

/**
 * Renderiza las habitaciones en el grid
 */
function renderRooms(rooms) {
    const container = document.querySelector('.rooms-grid-small');
    container.innerHTML = '';

    if (rooms.length === 0) {
        container.innerHTML = '<p class="no-results">No se encontraron habitaciones disponibles.</p>';
        return;
    }

    rooms.forEach(room => {
        const card = createRoomCard(room);
        container.appendChild(card);
    });
}

/**
 * Crea el elemento HTML para una habitación (Estilo Premium)
 */
function createRoomCard(room) {
    const div = document.createElement('div');
    div.className = 'room-card-small';
    div.dataset.type = room.tipoHabitacionNombre.toLowerCase();

    const imageUrl = getRoomImage(room.tipoHabitacionNombre);
    const isAvailable = room.estado === 'DISPONIBLE';

    div.innerHTML = `
        <div class="img-wrap">
            <img src="${imageUrl}" alt="${room.tipoHabitacionNombre}">
        </div>
        <div class="card-body">
            <p class="room-cat">${room.tipoHabitacionNombre}</p>
            <h3 class="room-title">Habitación ${room.numero}</h3>
            <p class="room-subtitle">Capacidad: ${getCapacidadText(room.tipoHabitacionNombre)}</p>
            <div class="room-features">
                ${getFeaturesHTML(room.tipoHabitacionNombre)}
            </div>
            <div class="badge ${isAvailable ? 'badge-available' : 'badge-limited'}">
                ${room.estado}
            </div>
            <div class="price-row">
                <div class="price-amount">S/ ${room.precio}</div>
                <div class="price-suffix">/ noche</div>
            </div>
            <button class="btn-reservar" 
                    ${!isAvailable ? 'disabled' : ''} 
                    onclick="openModal(${room.id}, '${room.tipoHabitacionNombre}', 'S/ ${room.precio}')">
                ${isAvailable ? 'Reservar Ahora' : 'No Disponible'}
            </button>
        </div>
    `;
    return div;
}

/**
 * Filtrado de habitaciones
 */
function filterRooms(type, btn) {
    // UI Feedback
    document.querySelectorAll('.filter-btn').forEach(b => b.classList.remove('active'));
    if (btn) btn.classList.add('active');

    if (type === 'all') {
        renderRooms(allRooms);
    } else {
        const filtered = allRooms.filter(r =>
            r.tipoHabitacionNombre.toLowerCase().includes(type.toLowerCase())
        );
        renderRooms(filtered);
    }
}

/**
 * Modal - Abrir
 */
function openModal(id, name, price) {
    selectedRoomId = id;
    document.getElementById('modalTitle').textContent = name;
    document.getElementById('summaryRoom').textContent = name;
    document.getElementById('summaryPrice').textContent = price;

    document.getElementById('modalOverlay').classList.add('open');
    document.body.style.overflow = 'hidden';

    // Auto-fill if logged in
    if (window.AuthService && AuthService.isLoggedIn()) {
        const email = AuthService.getUserEmail();
        if (email) {
            document.getElementById('guestEmail').value = email;
        }
    }

    // Set default dates
    const today = new Date();
    const tomorrow = new Date(today);
    tomorrow.setDate(today.getDate() + 1);

    const fmt = d => d.toISOString().split('T')[0];
    document.getElementById('modalCheckin').value = fmt(today);
    document.getElementById('modalCheckout').value = fmt(tomorrow);
}

/**
 * Modal - Cerrar
 */
function closeModal(e) {
    if (!e || e.target === document.getElementById('modalOverlay') || e.target.classList.contains('modal-close')) {
        document.getElementById('modalOverlay').classList.remove('open');
        document.body.style.overflow = '';
        selectedRoomId = null;
    }
}

/**
 * Confirmar Reserva - Lógica Completa (Cliente + Reserva)
 */
async function confirmReservation() {
    const btn = document.querySelector('.btn-confirm');
    const originalText = btn.textContent;

    // 1. Recolectar datos
    const dni = document.getElementById('guestDni').value.trim();
    const nombre = document.getElementById('guestName').value.trim();
    const email = document.getElementById('guestEmail').value.trim();
    const telefono = document.getElementById('guestPhone').value.trim();
    const fechaInicio = document.getElementById('modalCheckin').value;
    const fechaFin = document.getElementById('modalCheckout').value;

    if (!dni || !nombre || !email || !fechaInicio || !fechaFin) {
        alert('Por favor complete todos los campos obligatorios.');
        return;
    }

    try {
        btn.disabled = true;
        btn.textContent = 'Procesando...';

        // 2. Buscar o Crear Cliente
        let clienteId = await getOrCreateCliente({ dni, nombre, email, telefono });

        // 3. Crear Reserva
        const reservaRequest = {
            idCliente: clienteId,
            idHabitacion: selectedRoomId,
            fechaInicio: fechaInicio,
            fechaFin: fechaFin
        };

        const resReserva = await fetch(`${API_BASE_URL}/reservas`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${AuthService.getToken() || ''}`
            },
            body: JSON.stringify(reservaRequest)
        });

        const text = await resReserva.text();

        let data;

        try {
            data = JSON.parse(text);
        } catch {
            data = { message: text };
        }

        if (!resReserva.ok) {
            throw new Error(data.message || 'Error al crear la reserva');
        }

        // usar data directamente
        const reservaData = data;

        // 4. Éxito
        showSuccess(reservaData.idReserva);

    } catch (error) {
        console.error('Error en reserva:', error);
        alert('Error: ' + error.message);
    } finally {
        btn.disabled = false;
        btn.textContent = originalText;
    }
}

/**
 * Helper: Busca cliente por DNI, si no existe lo crea
 */
async function getOrCreateCliente(data) {
    // Buscar por DNI (Endpoint que añadimos al backend)
    const resBusqueda = await fetch(`${API_BASE_URL}/clientes/documento/${data.dni}`, {
        headers: {
            'Authorization': `Bearer ${AuthService.getToken() || ''}`
        }
    });

    if (resBusqueda.ok) {
        const cliente = await resBusqueda.json();
        return cliente.id;
    }

    // Si no existe (404), crear uno nuevo
    const nuevoCliente = {
        nombre: data.nombre.split(' ')[0],
        apellido: data.nombre.split(' ').slice(1).join(' ') || ' ',
        correo: data.email,
        telefono: data.telefono,
        documento: data.dni
    };

    const resCrear = await fetch(`${API_BASE_URL}/clientes`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${AuthService.getToken() || ''}`
        },
        body: JSON.stringify(nuevoCliente)
    });

    if (!resCrear.ok) throw new Error('No se pudo registrar la información del cliente');

    const clienteCreado = await resCrear.json();
    return clienteCreado.id;
}

function showSuccess(reservaId) {
    document.getElementById('reservationCode').textContent = `#HAR-${String(reservaId).padStart(5, '0')}`;
    document.getElementById('modalOverlay').classList.remove('open');
    document.getElementById('successOverlay').classList.add('open');
}

/**
 * Helpers Visuales
 */
function getRoomImage(type) {
    const images = {
        'suite': 'https://images.unsplash.com/photo-1578683010236-d716f9a3f461?w=600&q=80',
        'deluxe': 'https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?w=600&q=80',
        'estandar': 'https://images.unsplash.com/photo-1631049307264-da0ec9d70304?w=600&q=80'
    };
    const key = Object.keys(images).find(k => type.toLowerCase().includes(k));
    return images[key] || 'https://images.unsplash.com/photo-1566073771259-6a8506099945?w=600&q=80';
}

function getCapacidadText(type) {
    if (type.toLowerCase().includes('suite')) return '4 personas';
    if (type.toLowerCase().includes('deluxe')) return '3 personas';
    return '2 personas';
}

function getFeaturesHTML(type) {
    const features = type.toLowerCase().includes('suite')
        ? ['King Bed', 'Vista Lima', 'Jacuzzi']
        : ['WiFi', 'AC', 'TV'];

    return features.map(f => `<span class="feature-tag">${f}</span>`).join('');
}

function setupEventListeners() {
    // Delegación de eventos o listeners estáticos
}
