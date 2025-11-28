package com.marketplace.service;

import com.marketplace.dto.request.LoginRequest;
import com.marketplace.dto.request.RegisterRequest;
import com.marketplace.dto.response.AuthResponse;
import com.marketplace.entity.*;
import com.marketplace.enums.UserType;
import com.marketplace.exception.*;
import com.marketplace.repository.*;
import com.marketplace.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    private final UserRepository userRepository;
    private final MerchantRepository merchantRepository;
    private final CustomerRepository customerRepository;
    private final CartRepository cartRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public AuthResponse register(RegisterRequest req) {
        log.info("Register request for username: {}", req.name());
        if (userRepository.findByUsername(req.name()).isPresent()) {
            log.warn("Username already taken: {}", req.name());
            throw new BadRequestException("Username already taken");
        }

        User user = User.builder()
                .username(req.name())
                .surname(req.surname())
                .password(passwordEncoder.encode(req.password()))
                .type(UserType.valueOf(req.role()))
                .build();
        user = userRepository.save(user);
        log.info("User saved: {}", user.getUsername());

        if (user.getType() == UserType.MERCHANT) {
            log.info("Creating merchant for: {}", user.getUsername());
            Merchant merchant = Merchant.builder().user(user).companyName(req.companyName()).build();
            merchantRepository.save(merchant);
        } else {
            log.info("Creating customer and cart for: {}", user.getUsername());
            Customer customer = Customer.builder().user(user).balance(req.initialBalance()).build();
            customerRepository.save(customer);
            Cart cart = Cart.builder().user(user).items(new ArrayList<>()).build();
            cartRepository.save(cart);
        }

        String token = jwtUtil.generateToken(user.getUsername(), user.getType().name());
        log.info("Token generated for: {}", user.getUsername());
        return new AuthResponse(token);
    }

    public AuthResponse login(LoginRequest req) {
        log.info("Login attempt: {}", req.username());
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(req.username(), req.password()));
        User user = userRepository.findByUsername(req.username()).orElseThrow();
        log.info("Login successful: {}", user.getUsername());
        return new AuthResponse(jwtUtil.generateToken(user.getUsername(), user.getType().name()));
    }

    public User getCurrentUser() {
        String name = SecurityContextHolder.getContext().getAuthentication().getName();
        log.info("Fetching current user: {}", name);
        return userRepository.findByUsername(name).orElseThrow(() -> new NotFoundException("User not found"));
    }
}
