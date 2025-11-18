package com.giftandgo.repository;

import com.giftandgo.model.RequestLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repository for RequestLog entities.
 */
@Repository
public interface RequestLogRepository extends JpaRepository<RequestLog, UUID> {
}

