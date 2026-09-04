package com.campustrade.campus_trade.repository;

import com.campustrade.campus_trade.model.LoginHistory;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoginHistoryRepository
        extends JpaRepository<LoginHistory, Long> {

    List<LoginHistory> findAllByOrderByLoginTimeDesc();
}