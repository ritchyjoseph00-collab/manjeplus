package com.manjeplus;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entree de l'application ManJeplus.
 * 
 * ManJeplus est une application de livraison de nourriture en Haiti
 * (type Uber Eats) developpee avec Spring Boot.
 * 
 * Technologies utilisees :
 * - Spring Boot 3.2 + Spring Security + JWT pour l'authentification
 * - Spring Data JPA + MySQL pour la persistance des donnees
 * - WebSocket (STOMP) pour le suivi en temps reel des livraisons
 * - Leaflet + OpenStreetMap pour les cartes
 * - Nominatim pour le geocodage (adresses <-> coordonnees GPS)
 * - OSRM pour le calcul d'itineraires
 * - MonCash API pour les paiements en Gourdes Haitiennes (HTG)
 * 
 * @author ManJeplus Team
 */
@SpringBootApplication
public class ManJeplusApplication {

    public static void main(String[] args) {
        SpringApplication.run(ManJeplusApplication.class, args);
    }
}
