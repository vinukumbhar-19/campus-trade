package com.campustrade.campus_trade.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UserRegistrationDto {

    /* =========================================================
       NAME
    ========================================================== */

    @NotBlank(message = "Name is required")
    @Size(
        min = 2,
        max = 100,
        message = "Name must be between 2 and 100 characters"
    )
    private String name;


    /* =========================================================
       EMAIL
    ========================================================== */

    @NotBlank(message = "Email is required")
    @Email(
        message = "Please provide a valid email address"
    )
    private String email;


    /* =========================================================
       PASSWORD
       
       Password is required during registration.
       Minimum length = 8 characters.
    ========================================================== */

    @NotBlank(message = "Password is required")
    @Size(
        min = 8,
        message = "Password must be at least 8 characters"
    )
    private String password;


    /* =========================================================
       CONSTRUCTORS
    ========================================================== */

    public UserRegistrationDto() {
    }


    public UserRegistrationDto(
            String name,
            String email,
            String password) {

        this.name = name;
        this.email = email;
        this.password = password;
    }


    /* =========================================================
       GETTERS
    ========================================================== */

    public String getName() {
        return name;
    }


    public String getEmail() {
        return email;
    }


    public String getPassword() {
        return password;
    }


    /* =========================================================
       SETTERS
    ========================================================== */

    public void setName(String name) {
        this.name = name;
    }


    public void setEmail(String email) {
        this.email = email;
    }


    public void setPassword(String password) {
        this.password = password;
    }
}