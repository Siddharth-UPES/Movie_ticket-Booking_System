package com.grandlumiere.booking.dto;

import com.grandlumiere.booking.model.Customer;

public record CustomerDto(String email, String name, String mobileNumber) {
    public static CustomerDto from(Customer customer) {
        return new CustomerDto(
                customer.getEmail(),
                customer.getName(),
                customer.getMobileNumber());
    }
}
