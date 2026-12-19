package com.agile.projectmanager.service;

import com.agile.projectmanager.exception.BusinessRuleException;
import com.agile.projectmanager.exception.ResourceNotFoundException;
import com.agile.projectmanager.model.Projet;
import com.agile.projectmanager.model.ProjetMembre;
import com.agile.projectmanager.model.Role;
import com.agile.projectmanager.model.User;
import com.agile.projectmanager.repository.ProjetMembreRepository;
import com.agile.projectmanager.repository.ProjetRepository;
import com.agile.projectmanager.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProjetService {

    private final ProjetRepository repository;
    private final ProjetMembreRepository membreRepository;
    private final UserRepository userRepository;
    private final ProductBacklogService backlogService;

    public ProjetService(ProjetRepository repository,
                         ProjetMembreRepository membreRepository,
                         UserRepository userRepository,
                         ProductBacklogService backlogService) {
        this.repository = repository;
        this.membreRepository = membreRepository;
        this.userRepository = userRepository;
        this.backlogService = backlogService;
    }

    // ---------- CRUD projet ----------

    /** Cree le projet, son Product Backlog et l'epic par defaut de ce backlog. */
    public Projet creer(Projet projet) {
        projet.setId(null);
        Projet cree = repository.save(projet);
        cree.setProductBacklog(backlogService.creerPourProjet(cree));
        return cree;
    }

    @Transactional(readOnly = true)
    public List<Projet> lister() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Projet trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Projet", id));
    }

    public Projet modifier(Long id, Projet donnees) {
        Projet existant = trouver(id);
        existant.setNom(donnees.getNom());
        existant.setDescription(donnees.getDescription());
        existant.setDateDebut(donnees.getDateDebut());
        existant.setDateFin(donnees.getDateFin());
        return repository.save(existant);
    }

    /** Supprime le projet avec son backlog, ses epics, ses stories, ses sprints et ses membres. */
    public void supprimer(Long id) {
        Projet projet = trouver(id);
        // Detache les stories des sprints pour que la suppression en cascade ne viole aucune cle etrangere.
        projet.getSprints().forEach(s -> s.getUserStories().forEach(us -> us.setSprintBacklog(null)));
        repository.flush();
        repository.delete(projet);
    }

    // ---------- Membres et roles ----------

    /** Donne un role a un utilisateur dans le projet (il peut en cumuler plusieurs). */
    public ProjetMembre ajouterRole(Long projetId, Long userId, Role role) {
        Projet projet = trouver(projetId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        if (membreRepository.existsByProjetIdAndUserIdAndRole(projetId, userId, role)) {
            throw new BusinessRuleException("Cet utilisateur a deja le role " + role + " dans ce projet");
        }
        ProjetMembre membre = new ProjetMembre();
        membre.setProjet(projet);
        membre.setUser(user);
        membre.setRole(role);
        return membreRepository.save(membre);
    }

    /** Retire un role precis ; l'utilisateur quitte le projet quand il n'a plus aucun role. */
    public void retirerRole(Long projetId, Long membreId) {
        ProjetMembre membre = membreRepository.findById(membreId)
                .orElseThrow(() -> new ResourceNotFoundException("ProjetMembre", membreId));
        if (!membre.getProjet().getId().equals(projetId)) {
            throw new BusinessRuleException("Ce membre n'appartient pas a ce projet");
        }
        membreRepository.delete(membre);
    }

    @Transactional(readOnly = true)
    public List<ProjetMembre> listerMembres(Long projetId) {
        trouver(projetId);
        return membreRepository.findByProjetId(projetId);
    }

    /** Les roles d'un utilisateur dans un projet donne. */
    @Transactional(readOnly = true)
    public List<Role> rolesDe(Long projetId, Long userId) {
        return membreRepository.findByProjetIdAndUserId(projetId, userId).stream()
                .map(ProjetMembre::getRole)
                .toList();
    }

    /** Les projets auxquels participe un utilisateur. */
    @Transactional(readOnly = true)
    public List<Projet> projetsDe(Long userId) {
        return membreRepository.findByUserId(userId).stream()
                .map(ProjetMembre::getProjet)
                .distinct()
                .toList();
    }
}
