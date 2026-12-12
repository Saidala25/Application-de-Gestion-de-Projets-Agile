package com.agile.projectmanager.service;

import com.agile.projectmanager.exception.ResourceNotFoundException;
import com.agile.projectmanager.model.ProductBacklog;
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

    public ProductBacklog creer(ProductBacklog backlog) {
        backlog.setId(null);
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

    public ProductBacklog modifier(Long id, ProductBacklog donnees) {
        ProductBacklog existant = trouver(id);
        existant.setNom(donnees.getNom());
        existant.setDescription(donnees.getDescription());
        return repository.save(existant);
    }

    public void supprimer(Long id) {
        repository.delete(trouver(id));
    }
}
