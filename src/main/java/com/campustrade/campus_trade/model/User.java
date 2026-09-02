package com.campustrade.campus_trade.model;

import jakarta.persistence.*;

@Entity
@Table(
    name = "users",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = "email")
    }
)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false, length = 255)
    private String password;

    @Column(length = 150)
    private String college;

    @Column(length = 20)
    private String role = "USER";

    /*
     * Constructor
     */
    public User() {
        this.role = "USER";
    }

    /*
     * Constructor used during registration
     */
    public User(String name, String email, String password, String college) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.college = college;
        this.role = "USER";
    }

    /*
     * ID
     */
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    /*
     * Name
     */
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    /*
     * Email
     */
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    /*
     * Password
     */
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    /*
     * College
     */
    public String getCollege() {
        return college;
    }

    public void setCollege(String college) {
        this.college = college;
    }

    /*
     * Role
     */
    public String getRole() {
        return role;
    }

    public void setRole(String role) {

        if (role == null || role.trim().isEmpty()) {
            this.role = "USER";
        } else {
            this.role = role.toUpperCase();
        }
    }

    /*
     * Check whether user is Admin
     */
    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(this.role);
    }

    /*
     * Check whether user is normal User
     */
    public boolean isUser() {
        return !"ADMIN".equalsIgnoreCase(this.role);
    }

    /*
     * To String
     */
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", college='" + college + '\'' +
                ", role='" + role + '\'' +
                '}';
    }
}