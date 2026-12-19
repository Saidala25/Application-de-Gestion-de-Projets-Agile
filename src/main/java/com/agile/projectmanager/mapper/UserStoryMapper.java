package com.agile.projectmanager.mapper;

import com.agile.projectmanager.dto.StoryDto;
import com.agile.projectmanager.model.UserStory;
import com.agile.projectmanager.pattern.builder.UserStoryBuilder;
import org.springframework.stereotype.Component;

@Component
public class UserStoryMapper {
    /** Utilise le PATTERN BUILDER. */
    public UserStory toEntity(StoryDto.Request r) {
        return UserStoryBuilder.uneUserStory()
                .titre(r.titre()).description(r.description()).criteres(r.criteresAcceptation())
                .priorite(r.priorite()).valeurMetier(r.valeurMetier()).urgence(r.urgence())
                .reductionRisque(r.reductionRisque()).storyPoints(r.storyPoints())
                .build();
    }

    public StoryDto.Response toResponse(UserStory u) {
        return new StoryDto.Response(u.getId(), u.getTitre(), u.getDescription(), u.getCriteresAcceptation(),
                u.getPriorite(), u.getValeurMetier(), u.getUrgence(), u.getReductionRisque(),
                u.getStoryPoints(), u.getRang(), u.getStatut(), u.getScoreValeurEffort(),
                u.getEpic().getId(), u.getEpic().getTitre(),
                u.getSprintBacklog() == null ? null : u.getSprintBacklog().getId());
    }
}
