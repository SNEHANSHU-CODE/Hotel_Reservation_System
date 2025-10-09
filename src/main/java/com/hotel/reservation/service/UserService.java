package com.hotel.reservation.service;

import com.hotel.reservation.entity.UserAccount;
import com.hotel.reservation.repository.UserAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class UserService {
    private final UserAccountRepository userRepo;
    private final PasswordEncoder encoder;

    public UserService(UserAccountRepository userRepo, PasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.encoder = encoder;
    }

    public UserAccount registerUser(String username, String email, String password) {
        UserAccount user = new UserAccount();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(encoder.encode(password));
        return userRepo.save(user);
    }

    public Optional<UserAccount> findByUsername(String username) {
        return userRepo.findByUsername(username);
    }

    public Optional<UserAccount> findByEmail(String email) {
        return userRepo.findByEmail(email);
    }
}
