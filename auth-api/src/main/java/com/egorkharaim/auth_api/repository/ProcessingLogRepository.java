package com.egorkharaim.auth_api.repository;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import com.egorkharaim.auth_api.entity.ProcessingLog;

public interface ProcessingLogRepository extends JpaRepository<ProcessingLog, UUID> {
    
}
