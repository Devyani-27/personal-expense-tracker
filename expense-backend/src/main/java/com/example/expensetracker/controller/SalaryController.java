package com.example.expensetracker.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.expensetracker.model.User;
import com.example.expensetracker.repository.UserRepository;

@RestController
@RequestMapping("/api/salary")
public class SalaryController {

    @Autowired
    private UserRepository userRepository;

    // 🔹 Get the logged-in user's salary
    @GetMapping("/me")
    public ResponseEntity<Double> getSalary(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Double salary = user.getSalary();
        if (salary == null) {
            return ResponseEntity.ok(0.0); // Return 0 if not set
        }

        return ResponseEntity.ok(salary);
    }

    // 🔹 Update the logged-in user's salary
    @PutMapping("/me")
    public ResponseEntity<String> setSalary(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody SalaryRequest request
    ) {
        if (request.getSalary() == null || request.getSalary() <= 0) {
            return ResponseEntity.badRequest().body("Salary must be greater than zero");
        }

        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setSalary(request.getSalary());
        userRepository.save(user);

        return ResponseEntity.ok("Salary updated successfully");
    }

    // DTO for request body
    public static class SalaryRequest {
        private Double salary;

        public Double getSalary() {
            return salary;
        }

        public void setSalary(Double salary) {
            this.salary = salary;
        }
    }
}
