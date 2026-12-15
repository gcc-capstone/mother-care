package org.FamilyLifeNetwork.MotherCare.auth;

import jakarta.servlet.Filter;
import org.FamilyLifeNetwork.MotherCare.goal.Goal;
import org.FamilyLifeNetwork.MotherCare.goal.GoalCategories;
import org.FamilyLifeNetwork.MotherCare.goal.GoalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.FamilyLifeNetwork.MotherCare.auth.ResourceEndpointTests.sessionFor;
import static org.FamilyLifeNetwork.MotherCare.auth.ResourceEndpointTests.writeRequest;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@WebAppConfiguration
@ContextConfiguration(classes = ResourceEndpointTests.TestConfig.class)
class GoalEndpointTests {
    private static final String PATH = "/mother-care/api/v1/goals";
    private static final String BODY = """
            {"name":"Synthetic goal","category":"HEALTH","description":"Demo description",
             "frequency":"Daily","reminderFrequency":"Weekly","dueDate":"2027-01-15",
             "assignedDate":"2026-12-15","completed":false}
            """;

    @Autowired WebApplicationContext context;
    @Autowired GoalRepository repository;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        reset(repository);
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .build();
    }

    @Test
    void adminCanListGoalsAndReadOneGoal() throws Exception {
        Goal goal = fixture();
        when(repository.findAll()).thenReturn(List.of(goal));
        when(repository.findById(42L)).thenReturn(Optional.of(goal));

        mvc.perform(get(PATH).session(sessionFor("Admin")))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(42));
        mvc.perform(get(PATH + "/42").session(sessionFor("Admin")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Synthetic goal"));
    }

    @Test
    void adminCanReadEmptyGoalList() throws Exception {
        when(repository.findAll()).thenReturn(List.of());

        mvc.perform(get(PATH).session(sessionFor("Admin")))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
    }

    @Test
    void adminCanCreateGoalWithCsrfToken() throws Exception {
        when(repository.save(any(Goal.class))).thenAnswer(invocation -> {
            Goal goal = invocation.getArgument(0);
            assertNull(goal.getId());
            goal.setId(42L);
            return goal;
        });

        mvc.perform(writeRequest(post(PATH), "Admin", true).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost" + PATH + "/42"))
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.category").value("HEALTH"))
                .andExpect(jsonPath("$.completed").value(false));
    }

    @Test
    void adminCanUpdateGoalWithCsrfToken() throws Exception {
        when(repository.findById(42L)).thenReturn(Optional.of(fixture()));
        when(repository.save(any(Goal.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mvc.perform(writeRequest(put(PATH + "/42"), "Admin", true)
                        .content(BODY.replace("Synthetic goal", "Updated goal").replace("false", "true")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.name").value("Updated goal"))
                .andExpect(jsonPath("$.completed").value(true));
    }

    @Test
    void nonAdminsCannotReadOrWriteGoals() throws Exception {
        for (String role : new String[]{"Mother", "", null}) {
            int expected = role == null ? 401 : 403;
            mvc.perform(get(PATH).session(sessionFor(role)))
                    .andExpect(status().is(expected));
            mvc.perform(get(PATH + "/42").session(sessionFor(role)))
                    .andExpect(status().is(expected));
            mvc.perform(writeRequest(post(PATH), role, true).content(BODY))
                    .andExpect(status().is(expected));
            mvc.perform(writeRequest(put(PATH + "/42"), role, true).content(BODY))
                    .andExpect(status().is(expected));
        }
        verifyNoInteractions(repository);
    }

    @Test
    void adminWritesRequireCsrfToken() throws Exception {
        mvc.perform(writeRequest(post(PATH), "Admin", false).content(BODY))
                .andExpect(status().isForbidden());
        mvc.perform(writeRequest(put(PATH + "/42"), "Admin", false).content(BODY))
                .andExpect(status().isForbidden());
        verifyNoInteractions(repository);
    }

    @Test
    void invalidInputReturnsBadRequestBeforeRepositoryAccess() throws Exception {
        for (String body : List.of(BODY.replace("HEALTH", "UNKNOWN"),
                BODY.replace("2027-01-15", "invalid-date"),
                BODY.replace("Synthetic goal", " "),
                BODY.replace("\"completed\":false", "\"completed\":null"))) {
            mvc.perform(writeRequest(post(PATH), "Admin", true).content(body))
                    .andExpect(status().isBadRequest());
            mvc.perform(writeRequest(put(PATH + "/42"), "Admin", true).content(body))
                    .andExpect(status().isBadRequest());
        }
        verifyNoInteractions(repository);
    }

    @Test
    void missingGoalReturnsNotFoundForReadAndUpdate() throws Exception {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        mvc.perform(get(PATH + "/42").session(sessionFor("Admin")))
                .andExpect(status().isNotFound());
        mvc.perform(writeRequest(put(PATH + "/42"), "Admin", true).content(BODY))
                .andExpect(status().isNotFound());
        verify(repository, never()).save(any(Goal.class));
    }

    @Test
    void invalidIdReturnsBadRequest() throws Exception {
        mvc.perform(get(PATH + "/invalid").session(sessionFor("Admin")))
                .andExpect(status().isBadRequest());
        mvc.perform(writeRequest(put(PATH + "/invalid"), "Admin", true).content(BODY))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(repository);
    }

    private Goal fixture() {
        Goal goal = new Goal();
        goal.setId(42L);
        goal.setName("Synthetic goal");
        goal.setCategory(GoalCategories.HEALTH);
        return goal;
    }
}
