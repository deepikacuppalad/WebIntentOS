
package com.webintentos.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.webintentos.backend.entity.WorkflowConfiguration;

@Repository
public interface WorkflowConfigurationRepository
        extends JpaRepository<WorkflowConfiguration, Long> {

    Optional<WorkflowConfiguration> findByIntent(String intent);

}
