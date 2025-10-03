package com.example.expensetracker.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.expensetracker.model.Expense;
import com.example.expensetracker.model.User;
import com.example.expensetracker.repository.UserRepository;
import com.example.expensetracker.service.ExpenseService;

// DTO for sending updates
class BudgetUpdateResponse {
    private double usage;     // % of budget used
    private double forecast;  // % predicted by month-end

    public BudgetUpdateResponse(double usage, double forecast) {
        this.usage = usage;
        this.forecast = forecast;
    }

    public double getUsage() { return usage; }
    public double getForecast() { return forecast; }
}

@RestController
@RequestMapping("/api/expenses")
@CrossOrigin(origins = "http://localhost:3000")
public class ExpenseController {

    @Autowired private ExpenseService expenseService;
    @Autowired private UserRepository userRepo;
    @Autowired private SimpMessagingTemplate messagingTemplate;

    @GetMapping
    public List<Expense> getExpenses(Principal principal){
        User user = userRepo.findByUsername(principal.getName()).orElseThrow();
        return expenseService.getExpensesByUser(user);
    }

    @PostMapping
    public Expense addExpense(@RequestBody Expense expense, Principal principal){
        User user = userRepo.findByUsername(principal.getName()).orElseThrow();
        Expense saved = expenseService.addExpense(expense, user);

        // calculate usage + forecast (implement in service)
        double usage = expenseService.calculateBudgetUsage(user);
        double forecast = expenseService.predictOverspending(user);

        // push live update to user’s WebSocket topic
        messagingTemplate.convertAndSend(
            "/topic/budget-updates/" + user.getUsername(),
            new BudgetUpdateResponse(usage, forecast)
        );

        return saved;
    }
}
