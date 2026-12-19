package com.agile.projectmanager.mapper;

import com.agile.projectmanager.dto.SprintDto;
import com.agile.projectmanager.model.SprintBacklog;
import com.agile.projectmanager.model.StoryStatus;
import com.agile.projectmanager.model.UserStory;
import org.springframework.stereotype.Component;

@Component
public class SprintMapper {
    public SprintBacklog toEntity(SprintDto.Request r) {
        SprintBacklog s = new SprintBacklog();
        s.setNom(r.nom());
        s.setObjectif(r.objectif());
        s.setDateDebut(r.dateDebut());
        s.setDateFin(r.dateFin());
        return s;
    }

    public SprintDto.Response toResponse(SprintBacklog s) {
        int points = s.getUserStories().stream().mapToInt(UserStory::getStoryPoints).sum();
        return new SprintDto.Response(s.getId(), s.getNom(), s.getObjectif(), s.getDateDebut(), s.getDateFin(),
                s.getStatut(), s.getProjet().getId(), s.getUserStories().size(), points);
    }

    /** Burndown simplifie : points restants = points du sprint - points des stories DONE. */
    public SprintDto.Burndown burndown(SprintBacklog s) {
        int total = s.getUserStories().stream().mapToInt(UserStory::getStoryPoints).sum();
        int faits = s.getUserStories().stream().filter(u -> u.getStatut() == StoryStatus.DONE)
                .mapToInt(UserStory::getStoryPoints).sum();
        int storiesFaites = (int) s.getUserStories().stream().filter(u -> u.getStatut() == StoryStatus.DONE).count();
        return new SprintDto.Burndown(s.getId(), total, faits, total - faits,
                total == 0 ? 0 : (int) Math.round(100.0 * faits / total),
                s.getUserStories().size(), storiesFaites);
    }
}
