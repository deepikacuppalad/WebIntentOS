
package com.webintentos.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.webintentos.backend.entity.WorkflowExecution;

public interface WorkflowExecutionRepository
        extends JpaRepository<WorkflowExecution, Long> {

    List<WorkflowExecution> findByUserIdOrderByExecutedAtDesc(Long userId);
}
