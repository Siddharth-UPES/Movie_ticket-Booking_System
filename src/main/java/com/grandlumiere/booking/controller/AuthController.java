package com.grandlumiere.booking.controller;

import com.grandlumiere.booking.dto.CustomerDto;
import com.grandlumiere.booking.dto.LoginRequest;
import com.grandlumiere.booking.dto.RegisterRequest;
import com.grandlumiere.booking.model.Customer;
import com.grandlumiere.booking.service.CustomerService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final CustomerService customerService;

    public AuthController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequest request,
            HttpSession session) {
        Customer customer = customerService.authenticate(
                        request.email(),
                        request.password())
                .orElse(null);
        if (customer == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid email or password"));
        }

        session.setAttribute("customer", customer);
        return ResponseEntity.ok(CustomerDto.from(customer));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @Valid @RequestBody RegisterRequest request,
            HttpSession session) {
        Customer customer;
        try {
            customer = customerService.register(
                            request.name(),
                            request.email(),
                            request.password(),
                            request.mobileNumber())
                    .orElse(null);
        } catch (DataIntegrityViolationException exception) {
            customer = null;
        }

        if (customer == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "An account with this email already exists"));
        }

        session.setAttribute("customer", customer);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CustomerDto.from(customer));
    }

    @GetMapping("/me")
    public CustomerDto currentCustomer(HttpSession session) {
        return CustomerDto.from((Customer) session.getAttribute("customer"));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.noContent().build();
    }
}
