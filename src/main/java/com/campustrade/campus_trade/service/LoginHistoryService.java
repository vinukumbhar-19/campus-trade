package com.campustrade.campus_trade.service;

import com.campustrade.campus_trade.model.LoginHistory;
import com.campustrade.campus_trade.repository.LoginHistoryRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class LoginHistoryService {

    private final LoginHistoryRepository loginHistoryRepository;

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public LoginHistoryService(
            LoginHistoryRepository loginHistoryRepository) {

        this.loginHistoryRepository =
                loginHistoryRepository;
    }

    // =========================================================
    // SAVE LOGIN
    // =========================================================

    @Transactional
    public LoginHistory saveLogin(
            String email,
            String ipAddress) {

        if (email == null ||
                email.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Email cannot be empty."
            );
        }

        String cleanEmail =
                email.trim().toLowerCase();

        LoginHistory loginHistory =
                new LoginHistory(
                        cleanEmail,
                        LocalDateTime.now(),
                        ipAddress
                );

        return loginHistoryRepository.saveAndFlush(
                loginHistory
        );
    }

    // =========================================================
    // GET ALL LOGIN HISTORY
    // =========================================================

    @Transactional(readOnly = true)
    public List<LoginHistory> getAllLoginHistory() {

        return loginHistoryRepository
                .findAllByOrderByLoginTimeDesc();
    }
}