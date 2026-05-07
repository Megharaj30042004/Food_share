package com.foodshare.servlet;

import com.foodshare.dao.UserDAO;
import com.foodshare.model.User;
import com.foodshare.service.DemoDataService;
import com.foodshare.util.ApiResponse;
import com.foodshare.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/api/login")
public class LoginServlet extends HttpServlet {
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        LoginRequest loginRequest = JsonUtil.fromRequest(request, LoginRequest.class);
        if (loginRequest.email == null || loginRequest.password == null) {
            JsonUtil.write(response, HttpServletResponse.SC_BAD_REQUEST, ApiResponse.error("Email and password are required"));
            return;
        }

        try {
            User user = userDAO.findByEmailAndPassword(loginRequest.email, loginRequest.password);
            if (user == null) {
                JsonUtil.write(response, HttpServletResponse.SC_UNAUTHORIZED, ApiResponse.error("Invalid email or password"));
                return;
            }
            JsonUtil.write(response, HttpServletResponse.SC_OK, ApiResponse.ok("Login successful", user));
        } catch (SQLException exception) {
            User demoUser = DemoDataService.login(loginRequest.email, loginRequest.password);
            if (demoUser == null) {
                JsonUtil.write(response, HttpServletResponse.SC_UNAUTHORIZED, ApiResponse.error("Invalid email or password"));
                return;
            }
            JsonUtil.write(response, HttpServletResponse.SC_OK, ApiResponse.ok("Login successful in demo mode", demoUser));
        }
    }

    private static class LoginRequest {
        String email;
        String password;
    }
}
