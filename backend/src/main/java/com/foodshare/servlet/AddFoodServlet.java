package com.foodshare.servlet;

import com.foodshare.dao.FoodItemDAO;
import com.foodshare.model.FoodItem;
import com.foodshare.service.DemoDataService;
import com.foodshare.service.NotificationClient;
import com.foodshare.util.ApiResponse;
import com.foodshare.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

@WebServlet("/api/add-food")
public class AddFoodServlet extends HttpServlet {
    private final FoodItemDAO foodItemDAO = new FoodItemDAO();
    private final NotificationClient notificationClient = new NotificationClient();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        FoodItem foodItem = JsonUtil.fromRequest(request, FoodItem.class);
        String validationMessage = validate(foodItem);
        if (validationMessage != null) {
            JsonUtil.write(response, HttpServletResponse.SC_BAD_REQUEST, ApiResponse.error(validationMessage));
            return;
        }

        try {
            FoodItem createdFoodItem = foodItemDAO.create(foodItem);
            notificationClient.sendFoodAddedAlert(createdFoodItem);
            JsonUtil.write(response, HttpServletResponse.SC_CREATED, ApiResponse.ok("Food donation added", createdFoodItem));
        } catch (SQLException exception) {
            FoodItem demoFoodItem = DemoDataService.addFood(foodItem);
            JsonUtil.write(response, HttpServletResponse.SC_CREATED, ApiResponse.ok("Food donation added in demo mode", demoFoodItem));
        }
    }

    private String validate(FoodItem foodItem) {
        if (foodItem == null) {
            return "Donation payload is required";
        }
        if (foodItem.getTitle() == null || foodItem.getTitle().isBlank()) {
            return "Food title is required";
        }
        if (foodItem.getQuantity() == null || foodItem.getQuantity().isBlank()) {
            return "Quantity is required";
        }
        if (foodItem.getDonorId() <= 0) {
            return "Valid donor id is required";
        }
        if (foodItem.getAddress() == null || foodItem.getAddress().isBlank()) {
            return "Pickup address is required";
        }
        if (foodItem.getLocationLat() < -90 || foodItem.getLocationLat() > 90
                || foodItem.getLocationLong() < -180 || foodItem.getLocationLong() > 180) {
            return "Valid latitude and longitude are required";
        }
        try {
            LocalDateTime expiry = LocalDateTime.parse(foodItem.getExpiryTime());
            if (!expiry.isAfter(LocalDateTime.now())) {
                return "Expiry time must be in the future";
            }
        } catch (DateTimeParseException | NullPointerException exception) {
            return "Expiry time must use ISO local datetime format";
        }
        return null;
    }
}
