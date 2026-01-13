package com.example.los.UserAuthenticatioandAuthorization.Entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "User") // Matches your CREATE TABLE name
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "UserId")
    private Integer userId;

    @Column(name = "userName", unique = true, length = 50)
    @NotEmpty(message = "Username is required")
    private String userName;

    @Column(length = 255)
    @NotEmpty(message = "Password is required")
    private String password;

    @Column(length = 100)
    @Email(message = "Please provide a valid email")
    private String email;

    @Enumerated(EnumType.STRING) // Saves 'ADMIN', 'CUSTOMER' etc. as strings in DB
    @Column(columnDefinition = "ENUM('ADMIN', 'LOAN_OFFICER', 'CUSTOMER')")
    private Role role;

    // Enum definition
    public enum Role {
        ADMIN, LOAN_OFFICER, CUSTOMER
    }

}