package com.manjeplus.model;

import com.manjeplus.model.enums.Role;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entite User - Tous les utilisateurs (Admin, Client, Restaurant, Livreur).
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private boolean firstLogin = true;

    private Double latitude;
    private Double longitude;
    private String address;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public User() {}

    // === GETTERS / SETTERS ===
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public boolean isFirstLogin() { return firstLogin; }
    public void setFirstLogin(boolean firstLogin) { this.firstLogin = firstLogin; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    /** Initialise les dates avant insertion */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    /** Met a jour la date avant chaque update */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // === BUILDER (remplace @Builder de Lombok) ===
    public static UserBuilder builder() { return new UserBuilder(); }

    public static class UserBuilder {
        private final User u = new User();
        public UserBuilder name(String v) { u.name = v; return this; }
        public UserBuilder email(String v) { u.email = v; return this; }
        public UserBuilder password(String v) { u.password = v; return this; }
        public UserBuilder phone(String v) { u.phone = v; return this; }
        public UserBuilder role(Role v) { u.role = v; return this; }
        public UserBuilder active(boolean v) { u.active = v; return this; }
        public UserBuilder firstLogin(boolean v) { u.firstLogin = v; return this; }
        public UserBuilder latitude(Double v) { u.latitude = v; return this; }
        public UserBuilder longitude(Double v) { u.longitude = v; return this; }
        public UserBuilder address(String v) { u.address = v; return this; }
        public User build() { return u; }
    }
}