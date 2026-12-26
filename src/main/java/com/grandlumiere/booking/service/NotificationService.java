package com.grandlumiere.booking.service;

import com.grandlumiere.booking.model.Booking;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {
    private final SmsGateway smsGateway;

    public NotificationService(SmsGateway smsGateway) {
        this.smsGateway = smsGateway;
    }

    public boolean sendBookingConfirmation(Booking booking) {
        String message = "Grand Lumiere booking "
                + booking.getBookingCode()
                + " confirmed. Total INR "
                + booking.getTotalAmount()
                + ".";
        return smsGateway.send(
                booking.getCustomerMobile(),
                message);
    }

    public interface SmsGateway {
        boolean send(String mobileNumber, String message);
    }
}
