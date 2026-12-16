const API = {
    getToken() {
        return localStorage.getItem('bikerent_token');
    },
    getUser() {
        const raw = localStorage.getItem('bikerent_user');
        return raw ? JSON.parse(raw) : null;
    },
    getDriver() {
        const raw = localStorage.getItem('bikerent_driver');
        return raw ? JSON.parse(raw) : null;
    },
    saveSession(authResp) {
        localStorage.setItem('bikerent_token', authResp.token);
        localStorage.setItem('bikerent_user', JSON.stringify(authResp.user));
        if (authResp.driver) {
            localStorage.setItem('bikerent_driver', JSON.stringify(authResp.driver));
        } else {
            localStorage.removeItem('bikerent_driver');
        }
    },
    clearSession() {
        localStorage.removeItem('bikerent_token');
        localStorage.removeItem('bikerent_user');
        localStorage.removeItem('bikerent_driver');
    },
    async request(path, options = {}) {
        const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) };
        const token = this.getToken();
        if (token) {
            headers['X-Auth-Token'] = token;
        }
        const res = await fetch(path, { ...options, headers });
        if (res.status === 204) return null;
        const text = await res.text();
        const data = text ? JSON.parse(text) : null;
        if (!res.ok) {
            const msg = (data && data.message) ? data.message : `Request failed (${res.status})`;
            if (res.status === 401 && !path.startsWith('/api/auth/')) {
                this.clearSession();
                window.location.href = '/index.html';
            }
            throw new Error(msg);
        }
        return data;
    },
    get(path) {
        return this.request(path, { method: 'GET' });
    },
    post(path, body) {
        return this.request(path, { method: 'POST', body: body ? JSON.stringify(body) : undefined });
    },
    put(path, body) {
        return this.request(path, { method: 'PUT', body: body ? JSON.stringify(body) : undefined });
    },
    patch(path, body) {
        return this.request(path, { method: 'PATCH', body: body ? JSON.stringify(body) : undefined });
    },
    del(path) {
        return this.request(path, { method: 'DELETE' });
    }
};

function showToast(message, type = 'info') {
    let container = document.getElementById('toast-container');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toast-container';
        container.className = 'toast-container';
        document.body.appendChild(container);
    }
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    toast.textContent = message;
    container.appendChild(toast);
    setTimeout(() => {
        toast.remove();
    }, 4200);
}

function redirectByRole(role) {
    if (role === 'CUSTOMER') window.location.href = '/customer.html';
    else if (role === 'DRIVER') window.location.href = '/driver.html';
    else if (role === 'ADMIN') window.location.href = '/admin.html';
    else window.location.href = '/index.html';
}

async function ensureRole(expectedRole) {
    const token = API.getToken();
    const user = API.getUser();
    if (!token || !user) {
        window.location.href = '/index.html';
        return null;
    }
    try {
        const session = await API.get('/api/auth/me');
        API.saveSession(session);
        if (session.user.role !== expectedRole) {
            redirectByRole(session.user.role);
            return null;
        }
        return session;
    } catch (e) {
        API.clearSession();
        window.location.href = '/index.html';
        return null;
    }
}

async function logoutUser() {
    try {
        await API.post('/api/auth/logout');
    } catch (_) {}
    API.clearSession();
    window.location.href = '/index.html';
}

function formatDateTime(iso) {
    if (!iso) return '—';
    const d = new Date(iso);
    return d.toLocaleString([], { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' });
}

function badgeClass(status) {
    return 'badge badge-' + String(status || 'none').toLowerCase();
}

const PRESET_ZONES = [
    { name: 'Central Bengaluru (MG Road)', lat: 12.9716, lng: 77.5946, radiusKm: 5 },
    { name: 'Indiranagar & Domlur Zone', lat: 12.9784, lng: 77.6408, radiusKm: 4 },
    { name: 'Koramangala & HSR Zone', lat: 12.9279, lng: 77.6271, radiusKm: 5 },
    { name: 'Jayanagar & JP Nagar Zone', lat: 12.9250, lng: 77.5838, radiusKm: 4.5 },
    { name: 'Whitefield Tech Corridor', lat: 12.9698, lng: 77.7499, radiusKm: 6 }
];

function haversineKm(lat1, lng1, lat2, lng2) {
    const R = 6371;
    const toRad = x => (x * Math.PI) / 180;
    const dLat = toRad(lat2 - lat1);
    const dLng = toRad(lng2 - lng1);
    const a = Math.sin(dLat / 2) ** 2 + Math.cos(toRad(lat1)) * Math.cos(toRad(lat2)) * Math.sin(dLng / 2) ** 2;
    return Math.round(R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a)) * 100) / 100;
}

function createPinIcon(color, label) {
    return L.divIcon({
        className: 'custom-map-pin',
        html: `<div style="background:${color};color:#020617;font-weight:800;font-size:11px;padding:4px 8px;border-radius:999px;border:2px solid #fff;box-shadow:0 4px 12px rgba(0,0,0,0.5);white-space:nowrap;">${label}</div>`,
        iconSize: [null, null],
        iconAnchor: [20, 14]
    });
}
