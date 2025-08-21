package com.bookshop.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.bookshop.repository.FeedbackRepository;
import com.bookshop.repository.OrderRepository;
import com.bookshop.repository.BookRepository;
import com.bookshop.repository.UserRepository;

import java.util.HashMap;
import java.util.Map;

// This endpoint can be used to verify if the backend service is running properly

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api")
public class HealthController {
    
    @Autowired
    private FeedbackRepository feedbackRepository;
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private BookRepository bookRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("message", "Bookshop Backend is running");
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }
    
    @GetMapping("/health/database")
    public Map<String, Object> databaseHealth() {
        Map<String, Object> health = new HashMap<>();
        try {
            long feedbackCount = feedbackRepository.count();
            long orderCount = orderRepository.count();
            long bookCount = bookRepository.count();
            long userCount = userRepository.count();
            
            health.put("status", "OK");
            health.put("feedbacks", feedbackCount);
            health.put("orders", orderCount);
            health.put("books", bookCount);
            health.put("users", userCount);
        } catch (Exception e) {
            health.put("status", "ERROR");
            health.put("error", e.getMessage());
            e.printStackTrace();
        }
        return health;
    }
}
