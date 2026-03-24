package com.manjeplus.service;

import com.manjeplus.dto.request.MenuItemRequest;
import com.manjeplus.dto.response.MenuItemResponse;
import com.manjeplus.dto.response.RestaurantResponse;

import java.util.List;

/**
 * Service de gestion du menu pour le proprietaire de restaurant.
 */
public interface RestaurantMenuService {

    /** Recuperer mon restaurant */
    RestaurantResponse getMyRestaurant(String ownerEmail);

    /** Recuperer mon menu */
    List<MenuItemResponse> getMyMenu(String ownerEmail);

    /** Ajouter un plat au menu */
    MenuItemResponse addMenuItem(String ownerEmail, MenuItemRequest request);

    /** Modifier un plat du menu */
    MenuItemResponse updateMenuItem(String ownerEmail, Long itemId, MenuItemRequest request);

    /** Supprimer un plat du menu */
    void deleteMenuItem(String ownerEmail, Long itemId);

    /** Activer/desactiver un plat */
    MenuItemResponse toggleItemAvailability(String ownerEmail, Long itemId);

    /** Ouvrir/fermer le restaurant */
    void toggleRestaurantOpen(String ownerEmail);
}