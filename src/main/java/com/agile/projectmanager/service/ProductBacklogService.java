package com.agile.projectmanager.service;

import com.agile.projectmanager.exception.ResourceNotFoundException;
import com.agile.projectmanager.model.Epic;
import com.agile.projectmanager.model.ProductBacklog;
import com.agile.projectmanager.model.Projet;
import com.agile.projectmanager.repository.ProductBacklogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductBacklogService {

    private final ProductBacklogRepository repository;

    public ProductBacklogService(ProductBacklogRepository repository) {
        this.repository = repository;
    }

    /**
     * Cree le Product Backlog d'un projet, avec son epic par defaut.
     * Appele par ProjetService a la creation du projet.
     */
    public ProductBacklog creerPourProjet(Projet projet) {
        ProductBacklog backlog = new ProductBacklog();
        backlog.setNom("Product Backlog - " + projet.getNom());
        backlog.setProjet(projet);

        Epic parDefaut = new Epic();
        parDefaut.setTitre(Epic.NOM_EPIC_PAR_DEFAUT);
        parDefaut.setDescription("Epic par defaut : accueille les User Stories sans epic.");
        parDefaut.setParDefaut(true);
        parDefaut.setProductBacklog(backlog);
        backlog.getEpics().add(parDefaut);

        return repository.save(backlog);
    }

    @Transactional(readOnly = true)
    public List<ProductBacklog> lister() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public ProductBacklog trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ProductBacklog", id));
    }

    @Transactional(readOnly = true)
    public ProductBacklog trouverParProjet(Long projetId) {
        return repository.findByProjetId(projetId)
                .orElseThrow(() -> new ResourceNotFoundException("ProductBacklog du projet", projetId));
    }

    public ProductBacklog modifier(Long id, ProductBacklog donnees) {
        ProductBacklog existant = trouver(id);
        existant.setNom(donnees.getNom());
        existant.setDescription(donnees.getDescription());
        return repository.save(existant);
    }

    // Pas de suppression ni de creation isolees : le backlog vit et meurt avec son projet.
}
