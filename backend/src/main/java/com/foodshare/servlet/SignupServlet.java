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
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.SQLException;
import java.util.Set;

@WebServlet("/api/signup")
public class SignupServlet extends HttpServlet {
    private static final Set<String> ROLES = Set.of("Donor", "Volunteer", "NGO");
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        SignupRequest signupRequest = JsonUtil.fromRequest(request, SignupRequest.class);
        if (!isValid(signupRequest)) {
            JsonUtil.write(response, HttpServletResponse.SC_BAD_REQUEST, ApiResponse.error("Name, email, password, and valid role are required"));
            return;
        }

        try {
            User user = userDAO.create(
                    signupRequest.name,
                    signupRequest.email,
                    signupRequest.password,
                    signupRequest.role,
                    signupRequest.phone
            );
            JsonUtil.write(response, HttpServletResponse.SC_CREATED, ApiResponse.ok("Signup successful", user));
        } catch (SQLIntegrityConstraintViolationException exception) {
            JsonUtil.write(response, HttpServletResponse.SC_CONFLICT, ApiResponse.error("Email already exists"));
        } catch (SQLException exception) {
            User user = DemoDataService.signup(signupRequest.name, signupRequest.email, signupRequest.role, signupRequest.phone);
            JsonUtil.write(response, HttpServletResponse.SC_CREATED, ApiResponse.ok("Signup successful in demo mode", user));
        }
    }

    private boolean isValid(SignupRequest request) {
        return request != null
                && request.name != null && !request.name.isBlank()
                && request.email != null && !request.email.isBlank()
                && request.password != null && request.password.length() >= 6
                && request.role != null && ROLES.contains(request.role);
    }

    private static class SignupRequest {
        String name;
        String email;
        String password;
        String role;
        String phone;
    }
}
