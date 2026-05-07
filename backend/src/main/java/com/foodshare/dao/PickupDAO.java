package com.foodshare.dao;

import com.foodshare.config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class PickupDAO {
    public int create(Connection connection, String address, double locationLat, double locationLong) throws SQLException {
        String sql = "INSERT INTO pickups (address, location_lat, location_long) VALUES (?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, address);
            statement.setDouble(2, locationLat);
            statement.setDouble(3, locationLong);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Could not create pickup");
    }

    public int create(String address, double locationLat, double locationLong) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return create(connection, address, locationLat, locationLong);
        }
    }
}

