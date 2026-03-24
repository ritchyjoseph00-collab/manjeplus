package com.manjeplus.dto.response;

import com.manjeplus.model.enums.Role;

/**
 * DTO de reponse apres connexion reussie.
 * Contient le token JWT et les infos de l'utilisateur.
 */
public class AuthResponse {

    private String token;
    private String type = "Bearer";
    private Long userId;
    private String name;
    private String email;
    private Role role;
    private boolean firstLogin;

    public AuthResponse() {}

    // === GETTERS / SETTERS ===
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public boolean isFirstLogin() { return firstLogin; }
    public void setFirstLogin(boolean firstLogin) { this.firstLogin = firstLogin; }

    // === BUILDER ===
    public static AuthResponseBuilder builder() { return new AuthResponseBuilder(); }

    public static class AuthResponseBuilder {
        private final AuthResponse r = new AuthResponse();
        public AuthResponseBuilder token(String v) { r.token = v; return this; }
        public AuthResponseBuilder type(String v) { r.type = v; return this; }
        public AuthResponseBuilder userId(Long v) { r.userId = v; return this; }
        public AuthResponseBuilder name(String v) { r.name = v; return this; }
        public AuthResponseBuilder email(String v) { r.email = v; return this; }
        public AuthResponseBuilder role(Role v) { r.role = v; return this; }
        public AuthResponseBuilder firstLogin(boolean v) { r.firstLogin = v; return this; }
        public AuthResponse build() { return r; }
    }
}