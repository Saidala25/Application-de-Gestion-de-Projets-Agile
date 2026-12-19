package com.agile.projectmanager.repository;

import com.agile.projectmanager.model.Task;
import com.agile.projectmanager.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByUserStoryId(Long userStoryId);
    List<Task> findByAssigneId(Long userId);
    long countByAssigneIdAndStatutNot(Long userId, TaskStatus statut);
}
