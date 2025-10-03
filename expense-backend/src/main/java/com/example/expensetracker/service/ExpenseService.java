package com.example.expensetracker.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import com.example.expensetracker.dto.BudgetUpdate;
import com.example.expensetracker.model.Expense;
import com.example.expensetracker.model.User;
import com.example.expensetracker.repository.ExpenseRepository;

@Service
public class ExpenseService {

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate; // For WebSocket updates

    public List<Expense> getExpensesByUser(User user) {
        return expenseRepository.findByUser(user);
    }

    public Expense addExpense(Expense expense, User user) {
        expense.setUser(user);
        if (expense.getDate() == null) {
            expense.setDate(LocalDate.now());
        }

        Expense saved = expenseRepository.save(expense);

        // 🔹 Calculate new budget stats using user's salary
        double usage = calculateBudgetUsage(user);
        double forecast = predictOverspending(user);

        // 🔹 Push update to frontend via WebSocket
        BudgetUpdate update = new BudgetUpdate(usage, forecast);
        messagingTemplate.convertAndSend(
                "/topic/budget-updates/" + user.getUsername(),
                update
        );

        return saved;
    }

    public void deleteExpense(Long expenseId, User user) {
        expenseRepository.deleteById(expenseId);

        // Update budget after deletion
        double usage = calculateBudgetUsage(user);
        double forecast = predictOverspending(user);
        BudgetUpdate update = new BudgetUpdate(usage, forecast);
        messagingTemplate.convertAndSend(
                "/topic/budget-updates/" + user.getUsername(),
                update
        );
    }

    // 🔹 Calculate % usage of salary budget so far this month
    public double calculateBudgetUsage(User user) {
        if (user.getSalary() == null || user.getSalary() <= 0) {
            throw new IllegalStateException("User salary is not set. Please add salary before tracking budget.");
        }

        double monthlyBudget = user.getSalary();

        LocalDate now = LocalDate.now();
        LocalDate startOfMonth = now.withDayOfMonth(1);

        List<Expense> thisMonthExpenses =
                expenseRepository.findByUserAndDateBetween(user, startOfMonth, now);

        double total = thisMonthExpenses.stream()
                .mapToDouble(Expense::getAmount)
                .sum();

        return (total / monthlyBudget) * 100.0;
    }

    // 🔹 Predict overspending based on current pace
    public double predictOverspending(User user) {
        if (user.getSalary() == null || user.getSalary() <= 0) {
            throw new IllegalStateException("User salary is not set. Please add salary before tracking budget.");
        }

        double monthlyBudget = user.getSalary();

        LocalDate now = LocalDate.now();
        LocalDate startOfMonth = now.withDayOfMonth(1);
        LocalDate endOfMonth = now.withDayOfMonth(now.lengthOfMonth());

        List<Expense> thisMonthExpenses =
                expenseRepository.findByUserAndDateBetween(user, startOfMonth, now);

        double total = thisMonthExpenses.stream()
                .mapToDouble(Expense::getAmount)
                .sum();

        long daysElapsed = ChronoUnit.DAYS.between(startOfMonth, now) + 1;
        long daysInMonth = now.lengthOfMonth();

        double dailyAvg = total / daysElapsed;
        double forecastTotal = dailyAvg * daysInMonth;

        return (forecastTotal / monthlyBudget) * 100.0;
    }
}
