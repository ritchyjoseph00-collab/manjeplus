package com.manjeplus.service;

import com.manjeplus.dto.request.ChangePasswordRequest;
import com.manjeplus.dto.request.LoginRequest;
import com.manjeplus.dto.request.RegisterRequest;
import com.manjeplus.dto.response.AuthResponse;

/**
 * Service d'authentification.
 * Gere la connexion, l'inscription des clients et le changement de mot de passe.
 */
public interface AuthService {

    /** Connexion - retourne un token JWT si email/mdp valides */
    AuthResponse login(LoginRequest request);

    /** Inscription d'un CLIENT (seul role qui peut s'inscrire seul) */
    AuthResponse register(RegisterRequest request);

    /** Changement de mot de passe (surtout pour la premiere connexion) */
    void changePassword(String email, ChangePasswordRequest request);
}
