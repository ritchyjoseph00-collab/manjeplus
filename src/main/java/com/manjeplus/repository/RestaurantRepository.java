package com.manjeplus.repository;

import com.manjeplus.model.Restaurant;
import com.manjeplus.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour les operations sur les restaurants.
 */
@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    /** Trouve le restaurant d'un proprietaire */
    Optional<Restaurant> findByOwner(User owner);

    /** Tous les restaurants actifs et ouverts */
    List<Restaurant> findByActiveTrueAndOpenTrue();

    /** Tous les restaurants actifs */
    List<Restaurant> findByActiveTrue();

    /**
     * Recherche par nom ou type de cuisine (LIKE %query%).
     * Utilisee par la barre de recherche du client.
     */
    @Query("SELECT r FROM Restaurant r WHERE r.active = true AND " +
           "(LOWER(r.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(r.cuisineType) LIKE LOWER(CONCAT('%', :query, '%')))")
    List<Restaurant> searchByNameOrCuisine(@Param("query") String query);

    /**
     * Trouve les restaurants proches d'un point GPS dans un rayon donne.
     * Utilise la formule de Haversine pour calculer la distance.
     */
    @Query(value = "SELECT * FROM restaurants r WHERE r.active = true AND " +
            "(6371 * acos(cos(radians(:lat)) * cos(radians(r.latitude)) * " +
            "cos(radians(r.longitude) - radians(:lng)) + " +
            "sin(radians(:lat)) * sin(radians(r.latitude)))) < :radius",
            nativeQuery = true)
    List<Restaurant> findNearbyRestaurants(@Param("lat") double lat,
                                           @Param("lng") double lng,
                                           @Param("radius") double radius);
}