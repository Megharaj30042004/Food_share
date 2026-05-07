package com.foodshare.servlet;

import com.foodshare.util.ApiResponse;
import com.foodshare.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

@WebServlet("/api/health")
public class HealthServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        JsonUtil.write(response, HttpServletResponse.SC_OK, ApiResponse.ok("FoodShare API is running", Map.of("status", "UP")));
    }
}

