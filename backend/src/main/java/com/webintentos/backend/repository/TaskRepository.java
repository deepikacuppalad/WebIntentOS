
package com.webintentos.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.webintentos.backend.entity.Task;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    // Get all tasks belonging to a user.
    List<Task> findByUserId(Long userId);

    // Get pending tasks belonging to a user.
    List<Task> findByUserIdAndStatus(Long userId, String status);

    // Find a particular task belonging to a user.
    Optional<Task> findByIdAndUserId(Long id, Long userId);

    // Delete a task only if it belongs to the user.
    void deleteByIdAndUserId(Long id, Long userId);
}
