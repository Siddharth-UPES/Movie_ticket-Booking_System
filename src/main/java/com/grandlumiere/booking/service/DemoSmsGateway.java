package com.grandlumiere.booking.service;

import org.springframework.stereotype.Component;

@Component
public class DemoSmsGateway implements NotificationService.SmsGateway {
    @Override
    public boolean send(String mobileNumber, String message) {
        if (mobileNumber == null || mobileNumber.isBlank()) {
            return false;
        }

        System.out.println(
                "[Grand Lumiere SMS] To "
                        + mobileNumber
                        + ": "
                        + message);
        return true;
    }
}
