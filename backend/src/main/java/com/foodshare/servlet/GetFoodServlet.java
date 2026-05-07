package com.foodshare.servlet;

import com.foodshare.dao.FoodItemDAO;
import com.foodshare.model.FoodItem;
import com.foodshare.service.DemoDataService;
import com.foodshare.util.ApiResponse;
import com.foodshare.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/api/get-food")
public class GetFoodServlet extends HttpServlet {
    private final FoodItemDAO foodItemDAO = new FoodItemDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            List<FoodItem> foodItems = foodItemDAO.findAvailable();
            JsonUtil.write(response, HttpServletResponse.SC_OK, ApiResponse.ok("Available food loaded", foodItems));
        } catch (SQLException exception) {
            JsonUtil.write(response, HttpServletResponse.SC_OK, ApiResponse.ok("Available food loaded in demo mode", DemoDataService.getFoodItems()));
        }
    }
}
