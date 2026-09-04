package com.campustrade.campus_trade.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "login_history")
public class LoginHistory {

    // =========================================================
    // PRIMARY KEY
    // =========================================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    // =========================================================
    // USER EMAIL
    // =========================================================

    @Column(
            nullable = false,
            length = 150
    )
    private String email;


    // =========================================================
    // LOGIN TIME
    // =========================================================

    @Column(
            nullable = false
    )
    private LocalDateTime loginTime;


    // =========================================================
    // IP ADDRESS
    // =========================================================

    @Column(
            length = 45
    )
    private String ipAddress;


    // =========================================================
    // DEFAULT CONSTRUCTOR
    // =========================================================

    public LoginHistory() {
    }


    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public LoginHistory(
            String email,
            LocalDateTime loginTime,
            String ipAddress) {

        this.email = email;
        this.loginTime = loginTime;
        this.ipAddress = ipAddress;
    }


    // =========================================================
    // GET ID
    // =========================================================

    public Long getId() {
        return id;
    }


    // =========================================================
    // SET ID
    // =========================================================

    public void setId(Long id) {
        this.id = id;
    }


    // =========================================================
    // GET EMAIL
    // =========================================================

    public String getEmail() {
        return email;
    }


    // =========================================================
    // SET EMAIL
    // =========================================================

    public void setEmail(String email) {
        this.email = email;
    }


    // =========================================================
    // GET LOGIN TIME
    // =========================================================

    public LocalDateTime getLoginTime() {
        return loginTime;
    }


    // =========================================================
    // SET LOGIN TIME
    // =========================================================

    public void setLoginTime(LocalDateTime loginTime) {
        this.loginTime = loginTime;
    }


    // =========================================================
    // GET IP ADDRESS
    // =========================================================

    public String getIpAddress() {
        return ipAddress;
    }


    // =========================================================
    // SET IP ADDRESS
    // =========================================================

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }
}