package com.campustrade.campus_trade.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "login_history")
public class LoginHistory {

    /* =========================================================
       PRIMARY KEY
    ========================================================== */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    /* =========================================================
       USER EMAIL
    ========================================================== */

    @Column(
        nullable = false,
        length = 150
    )
    private String email;


    /* =========================================================
       LOGIN TIME
    ========================================================== */

    @Column(
        nullable = false
    )
    private LocalDateTime loginTime;


    /* =========================================================
       IP ADDRESS
    ========================================================== */

    @Column(
        length = 45
    )
    private String ipAddress;


    /* =========================================================
       DEFAULT CONSTRUCTOR
    ========================================================== */

    public LoginHistory() {
    }


    /* =========================================================
       CONSTRUCTOR
    ========================================================== */

    public LoginHistory(
            String email,
            LocalDateTime loginTime,
            String ipAddress) {

        this.email = email;
        this.loginTime = loginTime;
        this.ipAddress = ipAddress;
    }


    /* =========================================================
       GETTERS AND SETTERS
    ========================================================== */

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }


    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }


    public LocalDateTime getLoginTime() {
        return loginTime;
    }

    public void setLoginTime(LocalDateTime loginTime) {
        this.loginTime = loginTime;
    }


    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }
}