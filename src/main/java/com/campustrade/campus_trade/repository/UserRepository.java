package com.campustrade.campus_trade.repository;

import com.campustrade.campus_trade.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    /*
     * Find a user by email.
     *
     * Optional is used because the email may not exist.
     */
    Optional<User> findByEmail(String email);


    /*
     * Check whether an email is already registered.
     */
    boolean existsByEmail(String email);
}