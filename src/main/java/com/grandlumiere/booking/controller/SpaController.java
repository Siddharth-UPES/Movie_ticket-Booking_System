package com.grandlumiere.booking.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaController {
    @GetMapping({
            "/",
            "/login",
            "/now-playing",
            "/movies",
            "/movies/{id}",
            "/screenings/{id}/seats",
            "/checkout",
            "/confirmation/{bookingCode}",
            "/my-tickets"
    })
    public String app() {
        return "forward:/index.html";
    }
}
