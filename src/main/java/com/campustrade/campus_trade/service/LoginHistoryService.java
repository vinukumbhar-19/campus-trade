
package com.campustrade.campus_trade.service;

import com.campustrade.campus_trade.model.LoginHistory;
import com.campustrade.campus_trade.repository.LoginHistoryRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
public class LoginHistoryService {

    private final LoginHistoryRepository loginHistoryRepository;

    public LoginHistoryService(
            LoginHistoryRepository loginHistoryRepository) {

        this.loginHistoryRepository = loginHistoryRepository;
    }

    // Save a successful login.
    @Transactional
    public LoginHistory saveLogin(
            String email,
            String ipAddress) {

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Email cannot be empty."
            );
        }

        String cleanEmail = email.trim().toLowerCase();
        String cleanIpAddress = ipAddress;

        if (cleanIpAddress != null) {
            cleanIpAddress = cleanIpAddress.trim();

            if (cleanIpAddress.isEmpty()) {
                cleanIpAddress = null;
            }

            if (cleanIpAddress != null
                    && cleanIpAddress.length() > 45) {
                cleanIpAddress = cleanIpAddress.substring(0, 45);
            }
        }

        LoginHistory loginHistory = new LoginHistory(
                cleanEmail,
                LocalDateTime.now(ZoneId.systemDefault()),
                cleanIpAddress
        );

        return loginHistoryRepository.saveAndFlush(loginHistory);
    }

    // Get all records, newest first.
    @Transactional(readOnly = true)
    public List<LoginHistory> getAllLoginHistory() {

        return loginHistoryRepository
                .findAllByOrderByLoginTimeDesc();
    }

    // Get history for one selected user.
    @Transactional(readOnly = true)
    public List<LoginHistory> getLoginHistoryByEmail(
            String email) {

        if (email == null || email.trim().isEmpty()) {
            return List.of();
        }

        return loginHistoryRepository
                .findByEmailIgnoreCaseOrderByLoginTimeDesc(
                        email.trim()
                );
    }

    // Get paginated history for one selected user.
    @Transactional(readOnly = true)
    public Page<LoginHistory> getLoginHistoryByEmail(
            String email,
            int page,
            int size) {

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "User email cannot be empty."
            );
        }

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);

        Pageable pageable = PageRequest.of(
                safePage,
                safeSize,
                Sort.by(
                        Sort.Direction.DESC,
                        "loginTime"
                )
        );

        return loginHistoryRepository.findByEmailIgnoreCase(
                email.trim(),
                pageable
        );
    }

    // Count records for one selected user.
    @Transactional(readOnly = true)
    public long countLoginHistoryByEmail(String email) {

        if (email == null || email.trim().isEmpty()) {
            return 0;
        }

        return loginHistoryRepository
                .countByEmailIgnoreCase(email.trim());
    }

    // Total login record count.
    @Transactional(readOnly = true)
    public long countAllLoginHistory() {
        return loginHistoryRepository.count();
    }
}
