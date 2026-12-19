package com.agile.projectmanager.mapper;

import com.agile.projectmanager.dto.ProjetDto;
import com.agile.projectmanager.model.Projet;
import com.agile.projectmanager.model.ProjetMembre;
import org.springframework.stereotype.Component;

@Component
public class ProjetMapper {
    public Projet toEntity(ProjetDto.Request r) {
        Projet p = new Projet();
        p.setNom(r.nom());
        p.setDescription(r.description());
        p.setDateDebut(r.dateDebut());
        p.setDateFin(r.dateFin());
        return p;
    }

    public ProjetDto.Response toResponse(Projet p) {
        return new ProjetDto.Response(p.getId(), p.getNom(), p.getDescription(), p.getDateDebut(),
                p.getDateFin(), p.getProductBacklog() == null ? null : p.getProductBacklog().getId());
    }

    public ProjetDto.MembreResponse toResponse(ProjetMembre m) {
        return new ProjetDto.MembreResponse(m.getId(), m.getUser().getId(), m.getUser().getNom(), m.getRole());
    }
}
