package com.manjeplus.service.impl;

import com.manjeplus.dto.request.MenuItemRequest;
import com.manjeplus.dto.response.MenuItemResponse;
import com.manjeplus.dto.response.RestaurantResponse;
import com.manjeplus.exception.BadRequestException;
import com.manjeplus.exception.ResourceNotFoundException;
import com.manjeplus.model.MenuItem;
import com.manjeplus.model.Restaurant;
import com.manjeplus.model.User;
import com.manjeplus.repository.MenuItemRepository;
import com.manjeplus.repository.RestaurantRepository;
import com.manjeplus.repository.UserRepository;
import com.manjeplus.service.RestaurantMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Gere le menu du restaurant : CRUD plats + ouverture/fermeture.
 */
@Service
public class RestaurantMenuServiceImpl implements RestaurantMenuService {

    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;
    private final UserRepository userRepository;

    @Autowired
    public RestaurantMenuServiceImpl(RestaurantRepository restaurantRepository,
                                     MenuItemRepository menuItemRepository,
                                     UserRepository userRepository) {
        this.restaurantRepository = restaurantRepository;
        this.menuItemRepository = menuItemRepository;
        this.userRepository = userRepository;
    }

    /** Recupere le restaurant du proprietaire connecte */
    private Restaurant getRestaurantForOwner(String ownerEmail) {
        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> new BadRequestException("Utilisateur non trouve"));
        return restaurantRepository.findByOwner(owner)
                .orElseThrow(() -> new BadRequestException("Aucun restaurant associe a ce compte"));
    }

    @Override
    public RestaurantResponse getMyRestaurant(String ownerEmail) {
        Restaurant r = getRestaurantForOwner(ownerEmail);
        return mapRestaurant(r);
    }

    @Override
    public List<MenuItemResponse> getMyMenu(String ownerEmail) {
        Restaurant restaurant = getRestaurantForOwner(ownerEmail);
        return menuItemRepository.findByRestaurantId(restaurant.getId())
                .stream().map(this::mapMenuItem).collect(Collectors.toList());
    }

    @Override
    public MenuItemResponse addMenuItem(String ownerEmail, MenuItemRequest request) {
        Restaurant restaurant = getRestaurantForOwner(ownerEmail);

        MenuItem item = MenuItem.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .category(request.getCategory())
                .imageUrl(request.getImageUrl())
                .available(request.isAvailable())
                .restaurant(restaurant)
                .build();

        return mapMenuItem(menuItemRepository.save(item));
    }

    @Override
    public MenuItemResponse updateMenuItem(String ownerEmail, Long itemId, MenuItemRequest request) {
        Restaurant restaurant = getRestaurantForOwner(ownerEmail);
        MenuItem item = menuItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Plat", itemId));

        if (!item.getRestaurant().getId().equals(restaurant.getId())) {
            throw new BadRequestException("Ce plat n'appartient pas a votre restaurant");
        }

        item.setName(request.getName());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        item.setCategory(request.getCategory());
        item.setImageUrl(request.getImageUrl());
        item.setAvailable(request.isAvailable());

        return mapMenuItem(menuItemRepository.save(item));
    }

    @Override
    public void deleteMenuItem(String ownerEmail, Long itemId) {
        Restaurant restaurant = getRestaurantForOwner(ownerEmail);
        MenuItem item = menuItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Plat", itemId));

        if (!item.getRestaurant().getId().equals(restaurant.getId())) {
            throw new BadRequestException("Ce plat n'appartient pas a votre restaurant");
        }

        menuItemRepository.delete(item);
    }

    @Override
    public MenuItemResponse toggleItemAvailability(String ownerEmail, Long itemId) {
        Restaurant restaurant = getRestaurantForOwner(ownerEmail);
        MenuItem item = menuItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Plat", itemId));

        if (!item.getRestaurant().getId().equals(restaurant.getId())) {
            throw new BadRequestException("Ce plat n'appartient pas a votre restaurant");
        }

        item.setAvailable(!item.isAvailable());
        return mapMenuItem(menuItemRepository.save(item));
    }

    @Override
    public void toggleRestaurantOpen(String ownerEmail) {
        Restaurant restaurant = getRestaurantForOwner(ownerEmail);
        restaurant.setOpen(!restaurant.isOpen());
        restaurantRepository.save(restaurant);
    }

    // === MAPPERS ===

    private MenuItemResponse mapMenuItem(MenuItem m) {
        return MenuItemResponse.builder()
                .id(m.getId())
                .name(m.getName())
                .description(m.getDescription())
                .price(m.getPrice())
                .category(m.getCategory())
                .imageUrl(m.getImageUrl())
                .available(m.isAvailable())
                .build();
    }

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