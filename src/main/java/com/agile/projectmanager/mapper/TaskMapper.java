package com.agile.projectmanager.mapper;

import com.agile.projectmanager.dto.TaskDto;
import com.agile.projectmanager.model.Task;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {
    public Task toEntity(TaskDto.Request r) {
        Task t = new Task();
        t.setTitre(r.titre());
        t.setDescription(r.description());
        return t;
    }

    public TaskDto.Response toResponse(Task t) {
        return new TaskDto.Response(t.getId(), t.getTitre(), t.getDescription(), t.getStatut(),
                t.getUserStory().getId(),
                t.getAssigne() == null ? null : t.getAssigne().getId(),
                t.getAssigne() == null ? null : t.getAssigne().getNom());
    }
}
