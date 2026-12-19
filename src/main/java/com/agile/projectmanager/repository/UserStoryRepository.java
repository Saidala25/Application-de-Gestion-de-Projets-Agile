package com.agile.projectmanager.repository;

import com.agile.projectmanager.model.MoSCoW;
import com.agile.projectmanager.model.StoryStatus;
import com.agile.projectmanager.model.UserStory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserStoryRepository extends JpaRepository<UserStory, Long> {

    // Le backlog d'une story s'obtient via son epic : epic.productBacklog.id

    List<UserStory> findByEpicProductBacklogIdOrderByRangAsc(Long productBacklogId);

    List<UserStory> findByEpicProductBacklogIdAndStatutOrderByRangAsc(Long productBacklogId, StoryStatus statut);

    List<UserStory> findByEpicProductBacklogIdAndPrioriteOrderByRangAsc(Long productBacklogId, MoSCoW priorite);

    List<UserStory> findByEpicId(Long epicId);

    List<UserStory> findBySprintBacklogIdOrderByRangAsc(Long sprintId);
    int countByEpicProductBacklogId(Long productBacklogId);
}
