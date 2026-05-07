package com.foodshare.dao;

import com.foodshare.config.DatabaseConnection;
import com.foodshare.model.FoodItem;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class FoodItemDAO {
    private final PickupDAO pickupDAO = new PickupDAO();

    public FoodItem create(FoodItem foodItem) throws SQLException {
        String sql = """
                INSERT INTO food_items (title, quantity, expiry_time, status, donor_id, pickup_id, description)
                VALUES (?, ?, ?, 'Available', ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int pickupId = pickupDAO.create(
                        connection,
                        foodItem.getAddress(),
                        foodItem.getLocationLat(),
                        foodItem.getLocationLong()
                );

                try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    statement.setString(1, foodItem.getTitle());
                    statement.setString(2, foodItem.getQuantity());
                    statement.setTimestamp(3, Timestamp.valueOf(LocalDateTime.parse(foodItem.getExpiryTime())));
                    statement.setInt(4, foodItem.getDonorId());
                    statement.setInt(5, pickupId);
                    statement.setString(6, foodItem.getDescription());
                    statement.executeUpdate();

                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        if (keys.next()) {
                            foodItem.setId(keys.getInt(1));
                            foodItem.setPickupId(pickupId);
                            foodItem.setStatus("Available");
                        }
                    }
                }
                connection.commit();
                return foodItem;
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public List<FoodItem> findAvailable() throws SQLException {
        String sql = """
                SELECT f.id, f.title, f.quantity, f.expiry_time, f.status, f.donor_id, f.pickup_id,
                       f.description, u.name AS donor_name, p.address, p.location_lat, p.location_long
                FROM food_items f
                JOIN users u ON u.id = f.donor_id
                JOIN pickups p ON p.id = f.pickup_id
                WHERE f.status = 'Available' AND f.expiry_time > NOW()
                ORDER BY f.expiry_time ASC
                """;

        List<FoodItem> foodItems = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                foodItems.add(mapFoodItem(resultSet));
            }
        }
        return foodItems;
    }

    private FoodItem mapFoodItem(ResultSet resultSet) throws SQLException {
        FoodItem foodItem = new FoodItem();
        foodItem.setId(resultSet.getInt("id"));
        foodItem.setTitle(resultSet.getString("title"));
        foodItem.setQuantity(resultSet.getString("quantity"));
        foodItem.setExpiryTime(resultSet.getTimestamp("expiry_time").toLocalDateTime().toString());
        foodItem.setStatus(resultSet.getString("status"));
        foodItem.setDonorId(resultSet.getInt("donor_id"));
        foodItem.setDonorName(resultSet.getString("donor_name"));
        foodItem.setPickupId(resultSet.getInt("pickup_id"));
        foodItem.setDescription(resultSet.getString("description"));
        foodItem.setAddress(resultSet.getString("address"));
        foodItem.setLocationLat(resultSet.getDouble("location_lat"));
        foodItem.setLocationLong(resultSet.getDouble("location_long"));
        return foodItem;
    }
}

