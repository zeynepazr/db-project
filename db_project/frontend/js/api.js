(function () {
    const API_BASE_URL = window.API_BASE_URL || 'http://localhost:8080/api';
    const USER_KEY = 'bt_current_user';
    const SELECTED_SERVICE_KEY = 'selectedService';

    async function request(path, options = {}) {
        const config = {
            headers: {
                'Content-Type': 'application/json'
            },
            ...options
        };

        if (config.body && typeof config.body !== 'string') {
            config.body = JSON.stringify(config.body);
        }

        const response = await fetch(`${API_BASE_URL}${path}`, config);
        if (!response.ok) {
            const payload = await response.json().catch(() => ({}));
            throw new Error(payload.message || 'Beklenmeyen bir hata oluştu.');
        }
        return response.json();
    }

    function getCurrentUser() {
        const raw = localStorage.getItem(USER_KEY);
        if (!raw) {
            return null;
        }
        try {
            return JSON.parse(raw);
        } catch (_) {
            localStorage.removeItem(USER_KEY);
            return null;
        }
    }

    function saveCurrentUser(user) {
        localStorage.setItem(USER_KEY, JSON.stringify(user));
    }

    function clearCurrentUser() {
        localStorage.removeItem(USER_KEY);
    }

    function getSelectedService() {
        const raw = localStorage.getItem(SELECTED_SERVICE_KEY);
        if (!raw) {
            return null;
        }
        try {
            return JSON.parse(raw);
        } catch (_) {
            localStorage.removeItem(SELECTED_SERVICE_KEY);
            return null;
        }
    }

    function saveSelectedService(service) {
        localStorage.setItem(SELECTED_SERVICE_KEY, JSON.stringify(service));
    }

    function clearSelectedService() {
        localStorage.removeItem(SELECTED_SERVICE_KEY);
    }

    function formatTL(value) {
        return `${Number(value).toLocaleString('tr-TR')} TL`;
    }

    window.BuyTicketApi = {
        API_BASE_URL,
        request,
        getCurrentUser,
        saveCurrentUser,
        clearCurrentUser,
        getSelectedService,
        saveSelectedService,
        clearSelectedService,
        formatTL
    };
})();

