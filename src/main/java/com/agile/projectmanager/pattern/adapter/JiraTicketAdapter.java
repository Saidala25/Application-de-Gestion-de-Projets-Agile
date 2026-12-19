package com.agile.projectmanager.pattern.adapter;

import com.agile.projectmanager.model.MoSCoW;
import com.agile.projectmanager.model.UserStory;
import com.agile.projectmanager.pattern.builder.UserStoryBuilder;
import org.springframework.stereotype.Component;

/**
 * PATTERN ADAPTER : traduit un ticket Jira (priorite "High", estimation...) en UserStory.
 * Notre modele reste inchange ; seul l'adaptateur connait le format externe.
 */
@Component
public class JiraTicketAdapter implements ConvertisseurUserStory<TicketExterne> {

    @Override
    public UserStory convertir(TicketExterne t) {
        int points = t.estimation() == null ? 1 : Math.max(1, t.estimation());
        return UserStoryBuilder.uneUserStory()
                .titre("[" + t.cle() + "] " + t.resume())
                .description(t.detail())
                .priorite(convertirPriorite(t.priorite()))
                .storyPoints(points)
                .build();
    }

    private MoSCoW convertirPriorite(String p) {
        if (p == null) return MoSCoW.SHOULD_HAVE;
        return switch (p.trim().toLowerCase()) {
            case "highest", "critical", "blocker" -> MoSCoW.MUST_HAVE;
            case "high" -> MoSCoW.SHOULD_HAVE;
            case "medium" -> MoSCoW.COULD_HAVE;
            case "low", "lowest" -> MoSCoW.WONT_HAVE;
            default -> MoSCoW.SHOULD_HAVE;
        };
    }
}
