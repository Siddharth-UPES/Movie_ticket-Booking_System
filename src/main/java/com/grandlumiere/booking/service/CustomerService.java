package com.grandlumiere.booking.service;

import com.grandlumiere.booking.model.Customer;
import com.grandlumiere.booking.repository.CustomerRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public CustomerService(
            CustomerRepository customerRepository,
            BCryptPasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Optional<Customer> authenticate(
            String email,
            String password) {
        return customerRepository.findByEmailIgnoreCase(email)
                .filter(customer ->
                        passwordEncoder.matches(
                                password,
                                customer.getPasswordHash()));
    }

    @Transactional
    public Optional<Customer> register(
            String name,
            String email,
            String password,
            String mobileNumber) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        if (customerRepository.findByEmailIgnoreCase(normalizedEmail).isPresent()) {
            return Optional.empty();
        }

        Customer customer = new Customer(
                normalizedEmail,
                name.trim(),
                passwordEncoder.encode(password),
                mobileNumber.trim());
        return Optional.of(customerRepository.saveAndFlush(customer));
    }
}
