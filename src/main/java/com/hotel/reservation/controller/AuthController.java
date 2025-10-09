package com.hotel.reservation.controller;

import com.hotel.reservation.entity.UserAccount;
import com.hotel.reservation.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // Main auth page - handles both login and signup display
    @GetMapping("/auth")
    public String showAuthPage(@RequestParam(value = "signup", required = false) String signup, Model model) {
        model.addAttribute("user", new UserAccount());
        model.addAttribute("isSignUp", "true".equals(signup));
        return "auth";
    }

    // Login page - shows sign-in form
    @GetMapping("/login")
    public String showLoginForm(Model model) {
        model.addAttribute("user", new UserAccount());
        model.addAttribute("isSignUp", false);
        return "auth";
    }

    // Signup page - shows sign-up form
    @GetMapping("/signup")
    public String showSignupForm(Model model) {
        model.addAttribute("user", new UserAccount());
        model.addAttribute("isSignUp", true);
        return "auth";
    }

    @PostMapping("/signup")
    public String processSignup(@ModelAttribute("user") UserAccount user, Model model) {
        // Check if email already exists
        if (userService.findByEmail(user.getEmail()).isPresent()) {
            model.addAttribute("error", "Email already exists");
            model.addAttribute("isSignUp", true);
            return "auth";
        }
        
        // Check if username already exists
        if (userService.findByUsername(user.getUsername()).isPresent()) {
            model.addAttribute("error", "Username already exists");
            model.addAttribute("isSignUp", true);
            return "auth";
        }

        try {
            userService.registerUser(user.getUsername(), user.getEmail(), user.getPassword());
            model.addAttribute("successMessage", "Account created successfully! Please sign in.");
            model.addAttribute("isSignUp", false);
            return "auth";
        } catch (Exception e) {
            model.addAttribute("error", "Registration failed. Please try again.");
            model.addAttribute("isSignUp", true);
            return "auth";
        }
    }
}