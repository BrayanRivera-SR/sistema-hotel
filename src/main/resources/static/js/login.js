/**
 * login.js
 * Lógica específica para la página de login
 */

document.addEventListener('DOMContentLoaded', () => {
    // Redirigir si ya está logueado
    if (AuthService.isLoggedIn()) {
        window.location.href = 'index.html';
        return;
    }

    // Event Listeners para formularios
    const btnLogin = document.querySelector('#panel-login .btn-submit');
    const btnRegister = document.querySelector('#panel-register .btn-submit');
    const btnAdmin = document.querySelector('#panel-admin .btn-submit');

    if (btnLogin) btnLogin.addEventListener('click', handleLoginAction);
    if (btnRegister) btnRegister.addEventListener('click', handleRegisterAction);
    if (btnAdmin) btnAdmin.addEventListener('click', handleAdminAction);
});

async function handleLoginAction() {
    const email = document.getElementById('loginEmail').value.trim();
    const pass = document.getElementById('loginPass').value.trim();

    if (!validateLoginForm(email, pass)) return;

    try {
        await AuthService.login(email, pass);
        showToast('✓ Sesión iniciada — Bienvenido de vuelta');
        setTimeout(() => {
            window.location.href = 'index.html';
        }, 1000);
    } catch (error) {
        showToast(error.message, 'error');
    }
}

async function handleRegisterAction() {
    const nombre = document.getElementById('regNombre').value.trim();
    const apellido = document.getElementById('regApellido').value.trim();
    const email = document.getElementById('regEmail').value.trim();
    const pass = document.getElementById('regPass').value;
    const pass2 = document.getElementById('regPass2').value;

    if (!nombre || !apellido || !email || !pass) {
        showToast('Por favor, completa todos los campos', 'error');
        return;
    }

    if (pass !== pass2) {
        document.getElementById('regPassErr').style.display = 'block';
        document.getElementById('regPass2').classList.add('error');
        return;
    }
    
    document.getElementById('regPassErr').style.display = 'none';
    document.getElementById('regPass2').classList.remove('error');

    try {
        await AuthService.register(`${nombre} ${apellido}`, email, pass);
        showToast('✓ Cuenta creada exitosamente. Ahora puedes iniciar sesión.');
        setTimeout(() => {
            // Cambiar a la pestaña de login
            const loginTabBtn = document.querySelectorAll('.tab-btn')[0];
            switchTab('login', loginTabBtn);
        }, 1500);
    } catch (error) {
        showToast(error.message, 'error');
    }
}

async function handleAdminAction() {
    const email = document.getElementById('adminUser').value.trim();
    const pass = document.getElementById('adminPass').value.trim();

    if (!email || !pass) {
        showToast('Completa todos los campos', 'error');
        return;
    }

    try {
        const data = await AuthService.login(email, pass);
        if (data.rol === 'ADMIN' || data.rol === 'RECEPCIONISTA') {
            showToast('✓ Acceso concedido — Bienvenido al Panel de Control');
            setTimeout(() => {
                window.location.href = 'index.html'; // Aquí podría ir a /admin si existiera
            }, 1000);
        } else {
            AuthService.logout();
            showToast('No tienes permisos de administrador', 'error');
        }
    } catch (error) {
        showToast(error.message, 'error');
    }
}

function validateLoginForm(email, pass) {
    let valid = true;
    if (!email || !email.includes('@')) {
        document.getElementById('loginEmailErr').style.display = 'block';
        document.getElementById('loginEmail').classList.add('error');
        valid = false;
    } else {
        document.getElementById('loginEmailErr').style.display = 'none';
        document.getElementById('loginEmail').classList.remove('error');
    }
    
    if (!pass) {
        document.getElementById('loginPassErr').style.display = 'block';
        document.getElementById('loginPass').classList.add('error');
        valid = false;
    } else {
        document.getElementById('loginPassErr').style.display = 'none';
        document.getElementById('loginPass').classList.remove('error');
    }
    return valid;
}

// UI Helpers (estas se quedan aquí o se mueven a un util si son necesarias en más sitios)
function switchTab(tab, btn) {
    document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
    btn.classList.add('active');
    document.querySelectorAll('.form-panel').forEach(p => p.classList.remove('active'));
    document.getElementById('panel-' + tab).classList.add('active');
    
    const subtitles = {
        login: 'Inicia sesión para gestionar tus reservas.',
        register: 'Crea tu cuenta y comienza a reservar.',
        admin: 'Acceso exclusivo para personal del hotel.'
    };
    document.getElementById('formSubtitle').textContent = subtitles[tab];
    document.getElementById('adminNote').style.display = tab === 'admin' ? 'block' : 'none';
    document.getElementById('formSwitch').style.display = tab === 'admin' ? 'none' : 'block';
}

function showToast(msg, type = 'success') {
    const t = document.getElementById('toast');
    if (!t) return;
    t.textContent = msg;
    t.style.borderLeftColor = type === 'error' ? '#c62828' : 'var(--gold)';
    t.classList.add('show');
    setTimeout(() => t.classList.remove('show'), 3800);
}

// Hacer switchTab disponible globalmente para el onclick del HTML (aunque lo ideal es usar listeners)
window.switchTab = switchTab;
