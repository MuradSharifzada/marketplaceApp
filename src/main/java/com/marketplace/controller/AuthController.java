package com.marketplace.controller;

import com.marketplace.dto.LoginRequest;
import com.marketplace.dto.RegisterRequest;
import com.marketplace.entity.Customer;
import com.marketplace.entity.Merchant;
import com.marketplace.entity.User;
import com.marketplace.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/register/user")
    public ResponseEntity<User> registerUser(
            @RequestParam String name,
            @RequestParam String surname,
            @RequestParam String password) {
        User user = userService.registerUser(name, surname, password);
        return ResponseEntity.ok(user);
    }

    @PostMapping("/register/customer")
    public ResponseEntity<Customer> registerCustomer(
            @RequestParam String name,
            @RequestParam String surname,
            @RequestParam String password) {
        Customer customer = userService.registerCustomer(name, surname, password);
        return ResponseEntity.ok(customer);
    }

    @PostMapping("/register/merchant")
    public ResponseEntity<Merchant> registerMerchant(
            @RequestParam String name,
            @RequestParam String surname,
            @RequestParam String password,
            @RequestParam String companyName) {
        Merchant merchant = userService.registerMerchant(name, surname, password, companyName);
        return ResponseEntity.ok(merchant);
    }

    @PostMapping("/login")
    public ResponseEntity<User> login(
            @RequestParam String name,
            @RequestParam String password) {
        User user = userService.login(name, password);
        return ResponseEntity.ok(user);
    }
}
