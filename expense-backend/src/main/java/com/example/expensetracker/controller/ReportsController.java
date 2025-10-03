package com.example.expensetracker.controller;

import java.security.Principal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.expensetracker.model.Expense;
import com.example.expensetracker.model.User;
import com.example.expensetracker.repository.ExpenseRepository;
import com.example.expensetracker.repository.UserRepository;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "http://localhost:3000")
public class ReportsController {

    @Autowired private ExpenseRepository expenseRepo;
    @Autowired private UserRepository userRepo;

    // Monthly report: total per month
    @GetMapping("/monthly")
    public Map<String, Double> getMonthlyReport(Principal principal){
        User user = userRepo.findByUsername(principal.getName()).orElseThrow();
        List<Expense> expenses = expenseRepo.findByUser(user);

        Map<YearMonth, Double> report = expenses.stream()
                .collect(Collectors.groupingBy(
                        e -> YearMonth.from(e.getDate()),
                        Collectors.summingDouble(Expense::getAmount)
                ));

        // Convert YearMonth to String for frontend
        Map<String, Double> finalReport = new TreeMap<>();
        report.forEach((k,v) -> finalReport.put(k.toString(), v));

        return finalReport;
    }

    // Category-wise report: total per category
    @GetMapping("/category")
    public Map<String, Double> getCategoryReport(Principal principal){
        User user = userRepo.findByUsername(principal.getName()).orElseThrow();
        List<Expense> expenses = expenseRepo.findByUser(user);

        Map<String, Double> report = expenses.stream()
                .collect(Collectors.groupingBy(
                        Expense::getCategory,
                        Collectors.summingDouble(Expense::getAmount)
                ));

        return report;
    }
}
