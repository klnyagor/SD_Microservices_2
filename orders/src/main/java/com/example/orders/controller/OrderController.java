package com.example.orders.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
public class OrderController {

    static class Order {
        public int id;
        public int userId;
        public String item;

        public Order(int id, int userId, String item) {
            this.id = id;
            this.userId = userId;
            this.item = item;
        }
    }

    @GetMapping("/orders")
    public List<Map<String, Object>> getOrders() {
        List<Order> orders = Arrays.asList(
                new Order(101, 1, "Livro"),
                new Order(102, 2, "Notebook")
        );

        // 🔗 Comunicação com serviço users (Python)
        RestTemplate restTemplate = new RestTemplate();
        List<Map<String, Object>> users = restTemplate.getForObject("http://users:5000/users", List.class);

        List<Map<String, Object>> enriched = new ArrayList<>();

        for (Order order : orders) {
            users.stream()
                .filter(user -> ((Integer) user.get("id")) == order.userId)
                .findFirst()
                .ifPresent(user -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("order_id", order.id);
                    result.put("user_name", user.get("name"));
                    result.put("item", order.item);
                    enriched.add(result);
                });
        }

        return enriched;
    }
}