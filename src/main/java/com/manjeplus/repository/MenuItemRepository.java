package com.manjeplus.repository;

import com.manjeplus.model.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Repository pour l'entite MenuItem (plats du menu).
 */
@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    /** Trouver tous les plats d'un restaurant */
    List<MenuItem> findByRestaurantId(Long restaurantId);

    /** Trouver les plats disponibles d'un restaurant */
    List<MenuItem> findByRestaurantIdAndAvailableTrue(Long restaurantId);

    /** Trouver les plats par categorie dans un restaurant */
    List<MenuItem> findByRestaurantIdAndCategoryIgnoreCase(Long restaurantId, String category);

    /** Trouver les categories distinctes d'un restaurant */
    List<String> findDistinctCategoryByRestaurantId(Long restaurantId);
}
