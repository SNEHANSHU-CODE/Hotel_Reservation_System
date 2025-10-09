package com.hotel.reservation.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.ui.Model;
import org.springframework.security.core.Authentication;

@Controller
public class HomeController {
    
    @GetMapping("/")
    public String home(Model model, Authentication auth) {
        System.out.println("=== HOME CONTROLLER CALLED ===");
        if (auth != null) {
            System.out.println("User: " + auth.getName());
            model.addAttribute("username", auth.getName());
        }
        System.out.println("Returning 'home' template");
        return "home";
    }
    
    // Test to verify controller is working
    @GetMapping("/test")
    @ResponseBody
    public String test() {
        return "HomeController is working!";
    }
    
    // Handle request to avoid 404 errors
    @GetMapping("/favicon.ico")
    @ResponseBody
    public void favicon() {
        // Empty response to handle requests
    }
}