package com.marketplace.service;

import com.marketplace.entity.Customer;
import com.marketplace.entity.Merchant;
import com.marketplace.entity.User;
import com.marketplace.repository.CustomerRepository;
import com.marketplace.repository.MerchantRepository;
import com.marketplace.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final MerchantRepository merchantRepository;
//    private final PasswordEncoder passwordEncoder;

    public User registerUser(String name, String surname, String password) {
        if (userRepository.findByName(name).isPresent()) {
            throw new RuntimeException("User with this name already exists");
        }
        User user = new User();
        user.setName(name);
        user.setSurname(surname);
        user.setPassword(password);
        return userRepository.save(user);
    }

    public Customer registerCustomer(String name, String surname, String password) {
        User user = registerUser(name, surname, password);
        Customer customer = new Customer();
        customer.setUser(user);
        customer.setBalance(BigDecimal.ZERO);
        return customerRepository.save(customer);
    }

    public Merchant registerMerchant(String name, String surname, String password, String companyName) {
        User user = registerUser(name, surname, password);
        Merchant merchant = new Merchant();
        merchant.setUser(user);
        merchant.setCompanyName(companyName);
        return merchantRepository.save(merchant);
    }

    public User login(String name, String password) {
        User user = userRepository.findByName(name)
                .orElseThrow(() -> new RuntimeException("User not found"));
//        if (!passwordEncoder.(password, user.getPassword())) {
//            throw new RuntimeException("Invalid password");
//        }
        return user;
    }
}
