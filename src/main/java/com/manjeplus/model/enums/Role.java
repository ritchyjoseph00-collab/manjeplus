package com.manjeplus.model.enums;

/**
 * Roles utilisateur dans ManJeplus.
 * ADMIN      - Gere la plateforme, cree les comptes restaurants et livreurs
 * CLIENT     - Parcourt les menus, commande et paye via MonCash
 * RESTAURANT - Gere son menu, accepte/refuse les commandes
 * DELIVERY   - Accepte et effectue les livraisons
 */
public enum Role {
    ADMIN,
    CLIENT,
    RESTAURANT,
    DELIVERY
}
