package com.example.expensetracker.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.expensetracker.model.Expense;
import com.example.expensetracker.model.User;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    // Get all expenses for a user
    List<Expense> findByUser(User user);

    // Get expenses for a user between two dates
    List<Expense> findByUserAndDateBetween(User user, LocalDate startDate, LocalDate endDate);
}
