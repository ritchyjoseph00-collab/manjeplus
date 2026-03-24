/**
 * ============================================================
 * MANJEPLUS - Application JavaScript Principale
 * Gere l'authentification, les appels API, le panier et les cartes
 * ============================================================
 */

// ======== CONFIGURATION ========
const API_BASE = '/api';
const NOMINATIM_URL = 'https://nominatim.openstreetmap.org';

// ======== GESTION DU TOKEN JWT ========

/** Stocke le token JWT et les infos utilisateur dans localStorage */
function saveAuth(data) {
    localStorage.setItem('token', data.token);
    localStorage.setItem('userId', data.userId);
    localStorage.setItem('userName', data.name);
    localStorage.setItem('userEmail', data.email);
    localStorage.setItem('userRole', data.role);
    localStorage.setItem('firstLogin', data.firstLogin);
}

/** Recupere le token JWT */
function getToken() { return localStorage.getItem('token'); }

/** Recupere le role de l'utilisateur connecte */
function getRole() { return localStorage.getItem('userRole'); }

/** Verifie si l'utilisateur est connecte */
function isLoggedIn() { return !!getToken(); }

/** Deconnexion : supprime toutes les donnees locales */
function logout() {
    localStorage.clear();
    window.location.href = '/';
}

// ======== APPELS API ========

/**
 * Fonction generique pour les appels API.
 * Ajoute automatiquement le token JWT dans le header Authorization.
 * Gere les reponses non-JSON (ex: redirection Spring Security).
 */
async function apiCall(endpoint, method = 'GET', body = null) {
    const headers = { 'Content-Type': 'application/json' };
    const token = getToken();
    if (token) {
        headers['Authorization'] = 'Bearer ' + token;
    }

    const options = { method, headers };
    if (body) {
        options.body = JSON.stringify(body);
    }

    try {
        const response = await fetch(API_BASE + endpoint, options);

        // Lire la reponse en texte brut d'abord
        const text = await response.text();

        // Essayer de parser en JSON
        let data;
        try {
            data = JSON.parse(text);
        } catch (parseError) {
            // Le serveur a retourne du HTML — afficher l'erreur exacte
            console.error('Reponse non-JSON du serveur:', text.substring(0, 500));

            // Si 401/403, rediriger vers login
            if (response.status === 401 || response.status === 403) {
                localStorage.clear();
                showAlert('Session expiree, veuillez vous reconnecter', 'warning');
                setTimeout(() => window.location.href = '/login.html', 1500);
                throw new Error('Session expiree');
            }

            // Extraire le message d'erreur du HTML si possible
            const match = text.match(/<p>(.*?)<\/p>/) || text.match(/<title>(.*?)<\/title>/);
            const serverMsg = match ? match[1] : 'Erreur serveur interne';
            throw new Error(serverMsg);
        }

        if (!response.ok) {
            throw new Error(data.message || 'Erreur serveur');
        }
        return data;
    } catch (error) {
        console.error('API Error:', error);
        throw error;
    }
}

// ======== AUTHENTIFICATION ========

/** Connexion */
async function login(email, password) {
    const result = await apiCall('/auth/login', 'POST', { email, password });
    if (result.success) {
        saveAuth(result.data);
        redirectToDashboard(result.data.role);
    }
    return result;
}

/** Inscription client */
async function register(data) {
    const result = await apiCall('/auth/register', 'POST', data);
    if (result.success) {
        saveAuth(result.data);
        window.location.href = '/';
    }
    return result;
}

/** Changement de mot de passe */
async function changePassword(oldPassword, newPassword) {
    return await apiCall('/auth/change-password', 'POST', { oldPassword, newPassword });
}

/** Redirige vers le bon dashboard selon le role */
function redirectToDashboard(role) {
    switch (role) {
        case 'ADMIN': window.location.href = '/admin.html'; break;
        case 'RESTAURANT': window.location.href = '/restaurant-dashboard.html'; break;
        case 'DELIVERY': window.location.href = '/delivery-dashboard.html'; break;
        case 'CLIENT': window.location.href = '/'; break;
        default: window.location.href = '/';
    }
}

// ======== RESTAURANTS ========

/** Charger tous les restaurants */
async function loadRestaurants() {
    return await apiCall('/restaurants');
}

/** Charger un restaurant avec son menu */
async function loadRestaurant(id) {
    return await apiCall('/restaurants/' + id);
}

/** Rechercher des restaurants */
async function searchRestaurants(query) {
    return await apiCall('/restaurants/search?q=' + encodeURIComponent(query));
}

/** Charger les restaurants proches */
async function loadNearbyRestaurants(lat, lng, radius = 5) {
    return await apiCall('/restaurants/nearby?lat=' + lat + '&lng=' + lng + '&radius=' + radius);
}

// ======== PANIER ========

let cart = { restaurantId: null, restaurantName: '', items: [] };

/** Ajouter un plat au panier */
function addToCart(item, restaurantId, restaurantName) {
    if (cart.restaurantId && cart.restaurantId !== restaurantId) {
        if (!confirm('Votre panier contient des articles d\'un autre restaurant. Voulez-vous le vider ?')) {
            return;
        }
        cart = { restaurantId: null, restaurantName: '', items: [] };
    }

    cart.restaurantId = restaurantId;
    cart.restaurantName = restaurantName;

    const existing = cart.items.find(i => i.id === item.id);
    if (existing) {
        existing.quantity++;
    } else {
        cart.items.push({ ...item, quantity: 1 });
    }

    updateCartUI();
    saveCartToStorage();
    showAlert(item.name + ' ajoute au panier', 'success');
}

/** Modifier la quantite d'un article */
function updateCartItemQty(itemId, delta) {
    const item = cart.items.find(i => i.id === itemId);
    if (item) {
        item.quantity += delta;
        if (item.quantity <= 0) {
            cart.items = cart.items.filter(i => i.id !== itemId);
        }
    }
    if (cart.items.length === 0) {
        cart.restaurantId = null;
        cart.restaurantName = '';
    }
    updateCartUI();
    saveCartToStorage();
}

/** Calculer le total du panier */
function getCartTotal() {
    return cart.items.reduce((sum, item) => sum + (item.price * item.quantity), 0);
}

/** Sauvegarder le panier en localStorage */
function saveCartToStorage() {
    localStorage.setItem('cart', JSON.stringify(cart));
}

/** Charger le panier depuis localStorage */
function loadCartFromStorage() {
    const saved = localStorage.getItem('cart');
    if (saved) {
        try {
            cart = JSON.parse(saved);
        } catch (e) {
            cart = { restaurantId: null, restaurantName: '', items: [] };
        }
    }
}

/** Vider le panier */
function clearCart() {
    cart = { restaurantId: null, restaurantName: '', items: [] };
    localStorage.removeItem('cart');
    updateCartUI();
}

/** Mettre a jour l'affichage du panier */
function updateCartUI() {
    const cartCount = document.getElementById('cart-count');
    const cartItems = document.getElementById('cart-items');
    const cartTotal = document.getElementById('cart-total');

    if (cartCount) {
        const totalItems = cart.items.reduce((sum, i) => sum + i.quantity, 0);
        cartCount.textContent = totalItems;
    }

    if (cartItems) {
        if (cart.items.length === 0) {
            cartItems.innerHTML = '<p class="text-center" style="color:var(--gray);padding:2rem;">Votre panier est vide</p>';
        } else {
            cartItems.innerHTML = cart.items.map(item => `
                <div class="cart-item">
                    <div>
                        <div style="font-weight:600;">${item.name}</div>
                        <div class="price-htg">${item.price.toLocaleString()} HTG</div>
                    </div>
                    <div class="cart-item-qty">
                        <button onclick="updateCartItemQty(${item.id}, -1)">-</button>
                        <span>${item.quantity}</span>
                        <button onclick="updateCartItemQty(${item.id}, 1)">+</button>
                    </div>
                </div>
            `).join('');
        }
    }

    if (cartTotal) {
        cartTotal.textContent = getCartTotal().toLocaleString() + ' HTG';
    }
}

// ======== COMMANDES ========

/** Passer une commande (NE VIDE PAS le panier ici — attend le paiement) */
async function placeOrder(deliveryAddress, deliveryLat, deliveryLng, notes) {
    const orderData = {
        restaurantId: cart.restaurantId,
        items: cart.items.map(item => ({
            menuItemId: item.id,
            quantity: item.quantity
        })),
        deliveryAddress: deliveryAddress,
        deliveryLatitude: deliveryLat,
        deliveryLongitude: deliveryLng,
        notes: notes
    };

    return await apiCall('/orders', 'POST', orderData);
}

// ======== PAIEMENT ========

/** Initier le paiement MonCash pour une commande */
async function initiatePayment(orderId) {
    return await apiCall('/payment/initiate/' + orderId, 'POST');
}

// ======== UTILITAIRES UI ========

/** Afficher une notification */
function showAlert(message, type = 'success') {
    const alertDiv = document.createElement('div');
    alertDiv.className = 'alert alert-' + type;
    alertDiv.textContent = message;
    alertDiv.style.position = 'fixed';
    alertDiv.style.top = '80px';
    alertDiv.style.right = '20px';
    alertDiv.style.zIndex = '3000';
    alertDiv.style.minWidth = '300px';
    document.body.appendChild(alertDiv);
    setTimeout(() => alertDiv.remove(), 4000);
}

/** Formater un prix en HTG */
function formatHTG(amount) {
    return amount.toLocaleString() + ' HTG';
}

/** Formater une date */
function formatDate(dateStr) {
    if (!dateStr) return '-';
    const d = new Date(dateStr);
    return d.toLocaleDateString('fr-HT', {
        day: '2-digit', month: '2-digit', year: 'numeric',
        hour: '2-digit', minute: '2-digit'
    });
}

/** Obtenir le badge HTML pour un statut de commande */
function getStatusBadge(status) {
    const labels = {
        'CREATED': 'Creee',
        'PAID': 'Payee',
        'PREPARING': 'En preparation',
        'READY': 'Prete',
        'ON_THE_WAY': 'En livraison',
        'DELIVERED': 'Livree',
        'CANCELLED': 'Annulee',
        'REFUSED': 'Refusee'
    };
    return `<span class="badge badge-${status.toLowerCase()}">${labels[status] || status}</span>`;
}

/** Mettre a jour la navbar selon l'etat de connexion */
function updateNavbar() {
    const navLinks = document.getElementById('nav-links');
    if (!navLinks) return;

    if (isLoggedIn()) {
        const role = getRole();
        const name = localStorage.getItem('userName');
        let dashboardLink = '/';
        if (role === 'ADMIN') dashboardLink = '/admin.html';
        else if (role === 'RESTAURANT') dashboardLink = '/restaurant-dashboard.html';
        else if (role === 'DELIVERY') dashboardLink = '/delivery-dashboard.html';

        navLinks.innerHTML = `
            <a href="${dashboardLink}">Dashboard</a>
            <span style="color:rgba(255,255,255,0.7);">${name}</span>
            <button class="btn-logout" onclick="logout()">Deconnexion</button>
        `;
    } else {
        navLinks.innerHTML = `
            <a href="/login.html">Connexion</a>
            <a href="/register.html" class="btn btn-secondary btn-sm">Inscription</a>
        `;
    }
}

// ======== INITIALISATION ========
document.addEventListener('DOMContentLoaded', () => {
    updateNavbar();
    loadCartFromStorage();
    updateCartUI();
});