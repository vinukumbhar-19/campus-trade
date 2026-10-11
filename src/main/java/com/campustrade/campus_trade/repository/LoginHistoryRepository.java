
package com.campustrade.campus_trade.repository;

import com.campustrade.campus_trade.model.LoginHistory;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface LoginHistoryRepository
        extends JpaRepository<LoginHistory, Long> {

    // All login records, newest first.
    List<LoginHistory> findAllByOrderByLoginTimeDesc();

    // Login records for one selected account.
    List<LoginHistory> findByEmailIgnoreCaseOrderByLoginTimeDesc(
            String email
    );

    // Paginated login records for one selected account.
    Page<LoginHistory> findByEmailIgnoreCase(
            String email,
            Pageable pageable
    );

    // Count login records for one selected account.
    long countByEmailIgnoreCase(String email);

    // Export login records within a date range.
    List<LoginHistory>
    findAllByLoginTimeGreaterThanEqualAndLoginTimeLessThanOrderByLoginTimeDesc(
            LocalDateTime startDate,
            LocalDateTime endDate
    );
}
