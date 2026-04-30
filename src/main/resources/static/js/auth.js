/**
 * auth.js
 * Servicio global de autenticación para Hotel Arena
 */

const AUTH_CONFIG = {
    TOKEN_KEY: 'token',
    USER_EMAIL_KEY: 'user_email',
    USER_ROL_KEY: 'user_rol',
    LOGIN_URL: '/auth/login',
    REGISTER_URL: '/auth/register'
};

const AuthService = {
    /**
     * Guarda los datos de sesión en localStorage
     */
    saveSession(data) {
        localStorage.setItem(AUTH_CONFIG.TOKEN_KEY, data.token);
        localStorage.setItem(AUTH_CONFIG.USER_EMAIL_KEY, data.email);
        localStorage.setItem(AUTH_CONFIG.USER_ROL_KEY, data.rol);
    },

    /**
     * Limpia la sesión
     */
    logout() {
        localStorage.removeItem(AUTH_CONFIG.TOKEN_KEY);
        localStorage.removeItem(AUTH_CONFIG.USER_EMAIL_KEY);
        localStorage.removeItem(AUTH_CONFIG.USER_ROL_KEY);
        window.location.href = 'login.html';
    },

    /**
     * Obtiene el token actual
     */
    getToken() {
        return localStorage.getItem(AUTH_CONFIG.TOKEN_KEY);
    },

    /**
     * Verifica si hay una sesión activa
     */
    isLoggedIn() {
        return !!this.getToken();
    },

    /**
     * Obtiene el rol del usuario
     */
    getUserRol() {
        return localStorage.getItem(AUTH_CONFIG.USER_ROL_KEY);
    },

    /**
     * Obtiene el email del usuario
     */
    getUserEmail() {
        return localStorage.getItem(AUTH_CONFIG.USER_EMAIL_KEY);
    },

    /**
     * Realiza el login
     */
    async login(email, password) {
        const response = await fetch(AUTH_CONFIG.LOGIN_URL, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ email, password })
        });

        if (!response.ok) {
            const errorData = await response.json().catch(() => ({ message: 'Error en la autenticación' }));
            throw new Error(errorData.message || 'Credenciales incorrectas');
        }

        const data = await response.json();
        this.saveSession(data);
        return data;
    },

    /**
     * Realiza el registro de cliente
     */
    async register(nombre, email, password) {
        const response = await fetch(AUTH_CONFIG.REGISTER_URL, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ nombre, email, password })
        });

        if (!response.ok) {
            const errorMsg = await response.text();
            throw new Error(errorMsg || 'Error al registrar el usuario');
        }

        return true;
    },

    /**
     * Actualiza la barra de navegación según el estado de la sesión
     */
    updateNavbar() {
        const authItem = document.getElementById('nav-auth-item');
        if (!authItem) return;

        if (this.isLoggedIn()) {
            const email = this.getUserEmail();
            const rol = this.getUserRol();
            const displayName = email ? email.split('@')[0] : 'Usuario';
            
            authItem.innerHTML = `
                <div class="nav-user-info" style="display: flex; align-items: center; gap: 20px;">
                    <span class="user-greeting" style="font-size: 11px; letter-spacing: 2px; color: var(--gold-light); text-transform: uppercase;">
                        Hola, ${displayName} ${rol === 'ADMIN' ? '(Admin)' : ''}
                    </span>
                    <a href="#" id="btnLogout" class="nav-cta" style="border-color: rgba(255,255,255,0.2) !important; color: white !important;">
                        Salir
                    </a>
                </div>
            `;

            document.getElementById('btnLogout').addEventListener('click', (e) => {
                e.preventDefault();
                this.logout();
            });
        } else {
            authItem.innerHTML = `<a href="login.html" class="nav-cta">Acceder</a>`;
        }
    }
};

// Exportar para uso global
window.AuthService = AuthService;
