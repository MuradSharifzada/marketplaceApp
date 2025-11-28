package com.marketplace.entity;

import com.marketplace.enums.UserType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String username;

    @Column(nullable = false)
    private String surname;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserType type;

    @Column(nullable = false)
    private String password;

    // Added for login identification (usually email or username),
    // though not explicitly in schema lists, it's required for "Register & Login".
    // I will use 'name' as username if strict schema forbids extra columns,
    // but standard practice implies a unique identifier.
    // STRICT ADHERENCE: I will use 'name' (assuming unique) for login or add an email field if allowed.
    // *Decision*: I will use 'name' as the username for login to strictly follow the schema fields list.

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}