package com.agile.projectmanager.service;

import com.agile.projectmanager.exception.BusinessRuleException;
import com.agile.projectmanager.model.*;
import com.agile.projectmanager.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/** Test unitaire avec Mockito : les repositories sont simules, aucune base de donnees. */
@ExtendWith(MockitoExtension.class)
class TaskServiceTest {
    @Mock TaskRepository repository;
    @Mock UserStoryRepository storyRepository;
    @Mock UserRepository userRepository;
    @Mock ProjetMembreRepository membreRepository;
    @InjectMocks TaskService service;

    private Task tache() {
        Projet p = new Projet();
        p.setId(1L);
        ProductBacklog b = new ProductBacklog();
        b.setProjet(p);
        Epic e = new Epic();
        e.setProductBacklog(b);
        UserStory us = new UserStory();
        us.setEpic(e);
        Task t = new Task();
        t.setId(5L);
        t.setUserStory(us);
        return t;
    }

    @Test
    void affectationRefuseeSiLUtilisateurNEstPasDeveloppeurDuProjet() {
        when(repository.findById(5L)).thenReturn(Optional.of(tache()));
        when(membreRepository.existsByProjetIdAndUserIdAndRole(1L, 9L, Role.DEVELOPPEUR)).thenReturn(false);
        assertThrows(BusinessRuleException.class, () -> service.affecter(5L, 9L));
    }

    @Test
    void affectationAcceptee() {
        User dev = new User();
        dev.setId(9L);
        when(repository.findById(5L)).thenReturn(Optional.of(tache()));
        when(membreRepository.existsByProjetIdAndUserIdAndRole(1L, 9L, Role.DEVELOPPEUR)).thenReturn(true);
        when(userRepository.findById(9L)).thenReturn(Optional.of(dev));
        when(repository.save(any(Task.class))).thenAnswer(i -> i.getArgument(0));
        assertEquals(9L, service.affecter(5L, 9L).getAssigne().getId());
    }

    @Test
    void statutRefuseSiLaTransitionEstInterdite() {
        when(repository.findById(5L)).thenReturn(Optional.of(tache())); // TO_DO par defaut
        assertThrows(BusinessRuleException.class, () -> service.changerStatut(5L, TaskStatus.DONE));
    }
}
