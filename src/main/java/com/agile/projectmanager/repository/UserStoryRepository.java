package com.agile.projectmanager.repository;

import com.agile.projectmanager.model.MoSCoW;
import com.agile.projectmanager.model.StoryStatus;
import com.agile.projectmanager.model.UserStory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserStoryRepository extends JpaRepository<UserStory, Long> {

    List<UserStory> findByProductBacklogIdOrderByRangAsc(Long productBacklogId);

    List<UserStory> findByProductBacklogIdAndStatutOrderByRangAsc(Long productBacklogId, StoryStatus statut);

    List<UserStory> findByProductBacklogIdAndPrioriteOrderByRangAsc(Long productBacklogId, MoSCoW priorite);

    List<UserStory> findByEpicId(Long epicId);

    int countByProductBacklogId(Long productBacklogId);
}
