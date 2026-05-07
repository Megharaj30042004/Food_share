package com.foodshare.dao;

import com.foodshare.config.DatabaseConnection;
import com.foodshare.model.User;
import com.foodshare.util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class UserDAO {
    public User create(String name, String email, String password, String role, String phone) throws SQLException {
        String sql = "INSERT INTO users (name, email, password_hash, role, phone) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, name);
            statement.setString(2, email);
            statement.setString(3, PasswordUtil.sha256(password));
            statement.setString(4, role);
            statement.setString(5, phone);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    User user = new User();
                    user.setId(keys.getInt(1));
                    user.setName(name);
                    user.setEmail(email);
                    user.setRole(role);
                    user.setPhone(phone);
                    return user;
                }
            }
        }
        throw new SQLException("Could not create user");
    }

    public User findByEmailAndPassword(String email, String password) throws SQLException {
        String sql = "SELECT id, name, email, role, phone FROM users WHERE email = ? AND password_hash = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            statement.setString(2, PasswordUtil.sha256(password));
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapUser(resultSet);
                }
            }
        }
        return null;
    }

    private User mapUser(ResultSet resultSet) throws SQLException {
        User user = new User();
        user.setId(resultSet.getInt("id"));
        user.setName(resultSet.getString("name"));
        user.setEmail(resultSet.getString("email"));
        user.setRole(resultSet.getString("role"));
        user.setPhone(resultSet.getString("phone"));
        return user;
    }
}

