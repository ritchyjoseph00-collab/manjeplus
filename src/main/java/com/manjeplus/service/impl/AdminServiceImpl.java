package com.manjeplus.service.impl;

import com.manjeplus.dto.request.CreateDeliveryPersonRequest;
import com.manjeplus.dto.request.CreateRestaurantRequest;
import com.manjeplus.dto.response.RestaurantResponse;
import com.manjeplus.exception.BadRequestException;
import com.manjeplus.exception.ResourceNotFoundException;
import com.manjeplus.model.Restaurant;
import com.manjeplus.model.User;
import com.manjeplus.model.enums.Role;
import com.manjeplus.repository.RestaurantRepository;
import com.manjeplus.repository.UserRepository;
import com.manjeplus.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Cree restaurants et livreurs, gere les comptes.
 */
@Service
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AdminServiceImpl(UserRepository userRepository,
                            RestaurantRepository restaurantRepository,
                            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.restaurantRepository = restaurantRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public RestaurantResponse createRestaurant(CreateRestaurantRequest request) {
        if (userRepository.existsByEmail(request.getOwnerEmail())) {
            throw new BadRequestException("Cet email est deja utilise");
        }

        // 1. Creer le proprietaire (role RESTAURANT, firstLogin=true)
        User owner = User.builder()
                .name(request.getOwnerName())
                .email(request.getOwnerEmail())
                .password(passwordEncoder.encode(request.getOwnerPassword()))
                .phone(request.getOwnerPhone())
                .role(Role.RESTAURANT)
                .active(true)
                .firstLogin(true)
                .build();
        owner = userRepository.save(owner);

        // 2. Creer le restaurant lie au proprietaire
        Restaurant restaurant = Restaurant.builder()
                .name(request.getRestaurantName())
                .description(request.getDescription())
                .cuisineType(request.getCuisineType())
                .address(request.getAddress())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .phone(request.getPhone())
                .imageUrl(request.getImageUrl())  // NOUVEAU: sauvegarder l'image uploadee
                .deliveryFee(request.getDeliveryFee() != null ? request.getDeliveryFee() : 150.0)
                .estimatedPrepTime(request.getEstimatedPrepTime())
                .openingTime(request.getOpeningTime())
                .closingTime(request.getClosingTime())
                .owner(owner)
                .build();
        restaurant = restaurantRepository.save(restaurant);

        return mapRestaurant(restaurant);
    }

    @Override
    public User createDeliveryPerson(CreateDeliveryPersonRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Cet email est deja utilise");
        }

        User driver = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .role(Role.DELIVERY)
                .active(true)
                .firstLogin(true)
                .build();

        return userRepository.save(driver);
    }

    @Override
    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll()
                .stream().map(this::mapRestaurant).collect(Collectors.toList());
    }

    @Override
    public List<User> getAllDeliveryPersons() {
        return userRepository.findByRole(Role.DELIVERY);
    }

    @Override
    public void toggleUserStatus(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", userId));
        user.setActive(!user.isActive());
        userRepository.save(user);
    }

    // === MAPPER ===
    private RestaurantResponse mapRestaurant(Restaurant r) {
        return RestaurantResponse.builder()
                .id(r.getId())
                .name(r.getName())
                .description(r.getDescription())
                .cuisineType(r.getCuisineType())
                .address(r.getAddress())
                .latitude(r.getLatitude())
                .longitude(r.getLongitude())
                .phone(r.getPhone())
                .imageUrl(r.getImageUrl())
                .openingTime(r.getOpeningTime())
                .closingTime(r.getClosingTime())
                .rating(r.getRating())
                .totalRatings(r.getTotalRatings())
                .deliveryFee(r.getDeliveryFee())
                .estimatedPrepTime(r.getEstimatedPrepTime())
                .open(r.isOpen())
                .build();
    }
}
