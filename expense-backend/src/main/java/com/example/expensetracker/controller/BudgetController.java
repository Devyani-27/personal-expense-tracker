package com.example.expensetracker.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.expensetracker.dto.BudgetUpdate;
import com.example.expensetracker.model.User;
import com.example.expensetracker.repository.UserRepository;
import com.example.expensetracker.service.ExpenseService;

@RestController
@RequestMapping("/api/budget")
public class BudgetController {

    @Autowired
    private ExpenseService expenseService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private UserRepository userRepository; // to fetch user by username

    /**
     * Trigger budget update for a given user.
     * Example: POST /api/budget/update/john
     */
    @PostMapping("/update/{username}")
    public void sendBudgetUpdate(@PathVariable String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        double usage = expenseService.calculateBudgetUsage(user);
        double forecast = expenseService.predictOverspending(user);

        BudgetUpdate update = new BudgetUpdate(usage, forecast);

        // Push update to WebSocket subscribers
        messagingTemplate.convertAndSend("/topic/budget-updates/" + username, update);
    }
}
