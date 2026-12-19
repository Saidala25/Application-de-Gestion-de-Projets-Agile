package com.agile.projectmanager;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Test de bout en bout : JWT, roles par projet, REST, State, Command, Strategy, Sprint. */
@SpringBootTest
@AutoConfigureMockMvc
class ApiRestIntegrationTest {
    @Autowired MockMvc mvc;

    private String appelPost(String url, String token, String body, int statut) throws Exception {
        var req = post(url).contentType(MediaType.APPLICATION_JSON).content(body);
        if (token != null) req.header("Authorization", "Bearer " + token);
        return mvc.perform(req).andExpect(status().is(statut)).andReturn().getResponse().getContentAsString();
    }

    private String appelPut(String url, String token, String body, int statut) throws Exception {
        return mvc.perform(put(url).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().is(statut)).andReturn().getResponse().getContentAsString();
    }

    private String appelGet(String url, String token, int statut) throws Exception {
        return mvc.perform(get(url).header("Authorization", "Bearer " + token))
                .andExpect(status().is(statut)).andReturn().getResponse().getContentAsString();
    }

    /** Retourne {id, token}. */
    private Object[] utilisateur() throws Exception {
        String email = UUID.randomUUID().toString().substring(0, 8) + "@test.ma";
        String inscrit = appelPost("/api/auth/register", null,
                "{\"nom\":\"T\",\"email\":\"" + email + "\",\"motDePasse\":\"secret123\"}", 201);
        String login = appelPost("/api/auth/login", null,
                "{\"email\":\"" + email + "\",\"motDePasse\":\"secret123\"}", 200);
        return new Object[]{((Number) JsonPath.read(inscrit, "$.id")).longValue(), JsonPath.read(login, "$.token")};
    }

    @Test
    void parcoursComplet() throws Exception {
        mvc.perform(get("/api/projets")).andExpect(status().isUnauthorized()); // sans token

        Object[] alice = utilisateur();
        String ta = (String) alice[1];
        Long aliceId = (Long) alice[0];
        String bobToken = (String) utilisateur()[1];

        // projet : alice devient Product Owner
        String projet = appelPost("/api/projets", ta, "{\"nom\":\"Projet X\"}", 201);
        int projetId = JsonPath.read(projet, "$.id");
        int backlogId = JsonPath.read(projet, "$.backlogId");

        // story sans epic -> epic par defaut ; validation ; droits
        String story = appelPost("/api/backlogs/" + backlogId + "/user-stories", ta,
                "{\"titre\":\"Se connecter\",\"storyPoints\":3}", 201);
        int storyId = JsonPath.read(story, "$.id");
        assertEquals("Sans epic", JsonPath.read(story, "$.epicTitre"));
        mvc.perform(post("/api/backlogs/" + backlogId + "/user-stories").header("Authorization", "Bearer " + ta)
                .contentType(MediaType.APPLICATION_JSON).content("{\"titre\":\"\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs.titre").exists());
        appelPost("/api/backlogs/" + backlogId + "/user-stories", bobToken, "{\"titre\":\"intrus\"}", 403);

        // State : TO_DO -> DONE interdit ; TO_DO -> IN_PROGRESS ok ; Command : annulation
        appelPut("/api/user-stories/" + storyId + "/statut", ta, "{\"statut\":\"DONE\"}", 400);
        appelPut("/api/user-stories/" + storyId + "/statut", ta, "{\"statut\":\"IN_PROGRESS\"}", 200);
        appelPost("/api/backlogs/" + backlogId + "/annuler", ta, "", 200);
        assertEquals("TO_DO", JsonPath.read(appelGet("/api/user-stories/" + storyId, ta, 200), "$.statut"));

        // Factory + Strategy
        appelPost("/api/backlogs/" + backlogId + "/priorisation?technique=WSJF", ta, "", 200);
        appelPost("/api/backlogs/" + backlogId + "/priorisation?technique=inconnue", ta, "", 400);

        // Composite
        assertEquals("PRODUCT_BACKLOG", JsonPath.read(appelGet("/api/backlogs/" + backlogId + "/arbre", ta, 200), "$.type"));

        // Sprint : il faut le role SCRUM_MASTER (un utilisateur peut cumuler les roles)
        appelPost("/api/projets/" + projetId + "/sprints", ta, "{}", 403);
        appelPost("/api/projets/" + projetId + "/membres", ta,
                "{\"userId\":" + aliceId + ",\"role\":\"SCRUM_MASTER\"}", 201);
        String sprint = appelPost("/api/projets/" + projetId + "/sprints", ta, "{}", 201);
        int sprintId = JsonPath.read(sprint, "$.id");
        assertEquals("Sprint 1", JsonPath.read(sprint, "$.nom"));
        appelPost("/api/sprints/" + sprintId + "/user-stories/" + storyId, ta, "", 200);
        assertEquals(3, (int) JsonPath.read(appelGet("/api/sprints/" + sprintId + "/burndown", ta, 200), "$.pointsTotal"));

        // Tasks : creation par un developpeur, affectation automatique
        appelPost("/api/user-stories/" + storyId + "/tasks", ta, "{\"titre\":\"Coder\"}", 403);
        appelPost("/api/projets/" + projetId + "/membres", ta,
                "{\"userId\":" + aliceId + ",\"role\":\"DEVELOPPEUR\"}", 201);
        String task = appelPost("/api/user-stories/" + storyId + "/tasks", ta, "{\"titre\":\"Coder\"}", 201);
        int taskId = JsonPath.read(task, "$.id");
        appelPut("/api/tasks/" + taskId + "/assignation", ta, "{}", 200);
        appelGet("/api/dashboard", ta, 200);
    }
}
