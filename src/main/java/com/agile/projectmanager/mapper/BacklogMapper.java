package com.agile.projectmanager.mapper;

import com.agile.projectmanager.dto.BacklogDto;
import com.agile.projectmanager.model.Epic;
import com.agile.projectmanager.model.ProductBacklog;
import com.agile.projectmanager.pattern.composite.ElementBacklog;
import org.springframework.stereotype.Component;

@Component
public class BacklogMapper {
    public ProductBacklog toEntity(BacklogDto.Request r) {
        ProductBacklog b = new ProductBacklog();
        b.setNom(r.nom());
        b.setDescription(r.description());
        return b;
    }

    public BacklogDto.Response toResponse(ProductBacklog b) {
        return new BacklogDto.Response(b.getId(), b.getNom(), b.getDescription(), b.getProjet().getId());
    }

    public Epic toEntity(BacklogDto.EpicRequest r) {
        Epic e = new Epic();
        e.setTitre(r.titre());
        e.setDescription(r.description());
        return e;
    }

    public BacklogDto.EpicResponse toResponse(Epic e) {
        return new BacklogDto.EpicResponse(e.getId(), e.getTitre(), e.getDescription(), e.isParDefaut(),
                e.getProductBacklog().getId(), e.getUserStories().size());
    }

    /** Convertit recursivement l'arbre Composite en DTO. */
    public BacklogDto.NoeudResponse toResponse(ElementBacklog n) {
        return new BacklogDto.NoeudResponse(n.type(), n.titre(), n.storyPoints(), n.nombreStories(),
                n.pointsTermines(), n.progressionPourcent(),
                n.enfants().stream().map(this::toResponse).toList());
    }
}
