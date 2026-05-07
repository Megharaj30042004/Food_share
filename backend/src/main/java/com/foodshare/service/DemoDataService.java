package com.foodshare.service;

import com.foodshare.model.FoodItem;
import com.foodshare.model.User;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public final class DemoDataService {
    private static final AtomicInteger USER_ID = new AtomicInteger(100);
    private static final AtomicInteger FOOD_ID = new AtomicInteger(100);
    private static final List<FoodItem> FOOD_ITEMS = new ArrayList<>();

    static {
        FoodItem item = new FoodItem();
        item.setId(FOOD_ID.incrementAndGet());
        item.setTitle("Fresh vegetarian meals");
        item.setQuantity("40 packets");
        item.setExpiryTime(LocalDateTime.now().plusHours(8).toString());
        item.setStatus("Available");
        item.setDonorId(1);
        item.setDonorName("Demo Donor");
        item.setPickupId(1);
        item.setAddress("MG Road, Bengaluru");
        item.setLocationLat(12.9756);
        item.setLocationLong(77.6050);
        item.setDescription("Packed dinner meals ready for pickup.");
        FOOD_ITEMS.add(item);
    }

    private DemoDataService() {
    }

    public static User login(String email, String password) {
        if (!"password123".equals(password)) {
            return null;
        }

        if ("ngo@foodshare.test".equalsIgnoreCase(email)) {
            return user(2, "Demo NGO", "ngo@foodshare.test", "NGO");
        }
        if ("donor@foodshare.test".equalsIgnoreCase(email)) {
            return user(1, "Demo Donor", "donor@foodshare.test", "Donor");
        }
        return null;
    }

    public static User signup(String name, String email, String role, String phone) {
        User user = user(USER_ID.incrementAndGet(), name, email, role);
        user.setPhone(phone);
        return user;
    }

    public static synchronized FoodItem addFood(FoodItem foodItem) {
        foodItem.setId(FOOD_ID.incrementAndGet());
        foodItem.setPickupId(foodItem.getId());
        foodItem.setStatus("Available");
        foodItem.setDonorName("Demo Donor");
        FOOD_ITEMS.add(0, foodItem);
        return foodItem;
    }

    public static synchronized List<FoodItem> getFoodItems() {
        return new ArrayList<>(FOOD_ITEMS);
    }

    private static User user(int id, String name, String email, String role) {
        User user = new User();
        user.setId(id);
        user.setName(name);
        user.setEmail(email);
        user.setRole(role);
        user.setPhone("");
        return user;
    }
}

