package com.manjeplus.repository;

import com.manjeplus.model.User;
import com.manjeplus.model.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour l'entite User.
 * Spring Data JPA genere automatiquement les requetes SQL a partir des noms de methodes.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /** Trouver un utilisateur par son email (pour la connexion) */
    Optional<User> findByEmail(String email);

    /** Verifier si un email est deja utilise */
    boolean existsByEmail(String email);

    /** Trouver tous les utilisateurs d'un role donne (ex: tous les livreurs) */
    List<User> findByRole(Role role);

    /** Trouver tous les utilisateurs actifs d'un role donne */
    List<User> findByRoleAndActiveTrue(Role role);
}
