package com.foodshare.service;

import com.foodshare.model.FoodItem;
import com.google.gson.Gson;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;

public class NotificationClient {
    private final Gson gson = new Gson();
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public void sendFoodAddedAlert(FoodItem foodItem) {
        String notificationUrl = System.getenv("NOTIFICATION_URL");
        if (notificationUrl == null || notificationUrl.isBlank()) {
            return;
        }

        Map<String, Object> payload = new HashMap<>();
        payload.put("subject", "New food donation available");
        payload.put("message", foodItem.getTitle() + " (" + foodItem.getQuantity() + ") is available at " + foodItem.getAddress());

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(notificationUrl))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(payload)))
                .build();

        try {
            httpClient.send(request, HttpResponse.BodyHandlers.discarding());
        } catch (IOException | InterruptedException exception) {
            if (exception instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
        }
    }
}

