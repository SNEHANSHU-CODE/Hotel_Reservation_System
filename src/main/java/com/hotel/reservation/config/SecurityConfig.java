package com.hotel.reservation.config;

import com.hotel.reservation.repository.UserAccountRepository;
import com.hotel.reservation.entity.UserAccount;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    private final UserAccountRepository userRepo;

    public SecurityConfig(UserAccountRepository userRepo) {
        this.userRepo = userRepo;
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> {
            UserAccount user = userRepo.findByUsername(username)
                .or(() -> userRepo.findByEmail(username)) // Allow login with email or username
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
            
            return User.withUsername(user.getUsername())
                .password(user.getPassword())
                .roles("USER")
                .build();
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/auth", "/signup", "/login", "/test", "/favicon.ico", "/css/**", "/js/**", "/static/**").permitAll()
                .anyRequest().authenticated()
            )
            .formLogin(login -> login
                .loginPage("/login")
                .loginProcessingUrl("/login") // Process login form submissions
                .defaultSuccessUrl("/", true) // Force redirect to home page
                .successHandler((request, response, authentication) -> {
                    System.out.println("=== LOGIN SUCCESS - Redirecting to / ===");
                    response.sendRedirect("/");
                })
                .failureUrl("/login?error=true")
                .usernameParameter("username") // Accept email as username
                .passwordParameter("password")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout=true")
                .permitAll()
            )
            .csrf(csrf -> csrf.disable()); // Consider enabling CSRF in production
        
        return http.build();
    }
}
