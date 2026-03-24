package com.manjeplus.service;

import com.manjeplus.dto.request.CreateDeliveryPersonRequest;
import com.manjeplus.dto.request.CreateRestaurantRequest;
import com.manjeplus.dto.response.RestaurantResponse;
import com.manjeplus.model.User;

import java.util.List;

/**
 * Service Admin - Gestion des restaurants et livreurs.
 */
public interface AdminService {

    /** Creer un restaurant + proprietaire */
    RestaurantResponse createRestaurant(CreateRestaurantRequest request);

    /** Creer un livreur */
    User createDeliveryPerson(CreateDeliveryPersonRequest request);

    /** Lister tous les restaurants */
    List<RestaurantResponse> getAllRestaurants();

    /** Lister tous les livreurs */
    List<User> getAllDeliveryPersons();

    /** Activer/desactiver un compte */
    void toggleUserStatus(Long userId);
}