package com.nimap.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.nimap.user.model.ApiAuditLog;

@Repository
public interface ApiAuditLogRepository extends JpaRepository<ApiAuditLog, Long> {}
