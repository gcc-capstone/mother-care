package org.FamilyLifeNetwork.MotherCare.auth;

import jakarta.servlet.Filter;
import org.FamilyLifeNetwork.MotherCare.forms.Form;
import org.FamilyLifeNetwork.MotherCare.forms.FormAssignment;
import org.FamilyLifeNetwork.MotherCare.forms.FormAssignmentRepository;
import org.FamilyLifeNetwork.MotherCare.forms.FormResponse;
import org.FamilyLifeNetwork.MotherCare.forms.FormResponseRepository;
import org.FamilyLifeNetwork.MotherCare.parent.Parent;
import org.FamilyLifeNetwork.MotherCare.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.FamilyLifeNetwork.MotherCare.auth.FormAssignmentEndpointTests.ISSUER;
import static org.FamilyLifeNetwork.MotherCare.auth.FormAssignmentEndpointTests.MOTHER_ID;
import static org.FamilyLifeNetwork.MotherCare.auth.FormAssignmentEndpointTests.mother;
import static org.FamilyLifeNetwork.MotherCare.auth.FormAssignmentEndpointTests.signedIn;
import static org.FamilyLifeNetwork.MotherCare.auth.FormAssignmentEndpointTests.staff;
import static org.FamilyLifeNetwork.MotherCare.auth.ResourceEndpointTests.sessionFor;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@WebAppConfiguration
@ContextConfiguration(classes = ResourceEndpointTests.TestConfig.class)
class MyFormsEndpointTests {
    private static final String PATH = "/mother-care/api/v1/me/forms";
    private static final UUID OTHER_MOTHER_ID = UUID.fromString("00000000-0000-0000-0000-00000000000c");
    private static final String ANSWERS = "{\"answers\":{\"q1\":\"Doing okay\"}}";

    @Autowired WebApplicationContext context;
    @Autowired FormAssignmentRepository assignments;
    @Autowired FormResponseRepository responses;
    @Autowired UserRepository users;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        reset(assignments, responses, users);
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .build();
        when(users.findByOidcIssuerAndOidcSubject(ISSUER, "mother-1")).thenReturn(Optional.of(mother()));
        when(users.findByOidcIssuerAndOidcSubject(ISSUER, "mother-2")).thenReturn(Optional.of(otherMother()));
    }

    @Test
    void motherSeesHerAssignedForms() throws Exception {
        when(assignments.findAllByParent_IdOrderByDueDateAsc(MOTHER_ID)).thenReturn(List.of(assignment()));

        mvc.perform(signedIn(get(PATH), "Mother", "mother-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].assignmentId").value("7"))
                .andExpect(jsonPath("$[0].form.title").value("Synthetic check-in"))
                .andExpect(jsonPath("$[0].form.questions[0].label").value("How are you?"))
                .andExpect(jsonPath("$[0].dueDate").value("2026-12-20"))
                .andExpect(jsonPath("$[0].status").value("Assigned"));
    }

    @Test
    void motherCanOpenOneOfHerForms() throws Exception {
        when(assignments.findByIdAndParent_Id(7L, MOTHER_ID)).thenReturn(Optional.of(assignment()));

        mvc.perform(signedIn(get(PATH + "/7"), "Mother", "mother-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assignmentId").value("7"))
                .andExpect(jsonPath("$.form.questions.length()").value(1));
    }

    @Test
    void anotherMotherCannotSeeOrSubmitHerForm() throws Exception {
        // Assignment 7 belongs to mother-1, so looking it up for mother-2 finds nothing
        when(assignments.findByIdAndParent_Id(7L, OTHER_MOTHER_ID)).thenReturn(Optional.empty());

        mvc.perform(signedIn(get(PATH + "/7"), "Mother", "mother-2"))
                .andExpect(status().isNotFound());
        mvc.perform(signedIn(post(PATH + "/7/responses"), "Mother", "mother-2").content(ANSWERS))
                .andExpect(status().isNotFound());
        verify(responses, never()).save(any());
    }

    @Test
    void motherCanSubmitAnswers() throws Exception {
        FormAssignment assignment = assignment();
        when(assignments.findByIdAndParent_Id(7L, MOTHER_ID)).thenReturn(Optional.of(assignment));
        when(assignments.save(assignment)).thenReturn(assignment);

        mvc.perform(signedIn(post(PATH + "/7/responses"), "Mother", "mother-1").content(ANSWERS))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Completed"));

        // Her answers are saved with a copy of the questions, and the form is marked completed
        ArgumentCaptor<FormResponse> saved = ArgumentCaptor.forClass(FormResponse.class);
        verify(responses).save(saved.capture());
        assertTrue(saved.getValue().getFormContent().contains("\"answers\":{\"q1\":\"Doing okay\"}"));
        assertTrue(saved.getValue().getFormContent().contains("\"label\":\"How are you?\""));
        assertEquals("Completed", assignment.getStatus());
    }

    @Test
    void submittingWithoutARequiredAnswerReturnsBadRequest() throws Exception {
        when(assignments.findByIdAndParent_Id(7L, MOTHER_ID)).thenReturn(Optional.of(assignment()));

        mvc.perform(signedIn(post(PATH + "/7/responses"), "Mother", "mother-1").content("{\"answers\":{\"q1\":\"  \"}}"))
                .andExpect(status().isBadRequest());
        verify(responses, never()).save(any());
    }

    @Test
    void submittingTwiceReturnsConflict() throws Exception {
        FormAssignment assignment = assignment();
        ReflectionTestUtils.setField(assignment, "status", "Completed");
        when(assignments.findByIdAndParent_Id(7L, MOTHER_ID)).thenReturn(Optional.of(assignment));

        mvc.perform(signedIn(post(PATH + "/7/responses"), "Mother", "mother-1").content(ANSWERS))
                .andExpect(status().isConflict());
        verify(responses, never()).save(any());
    }

    @Test
    void adminsAndSignedOutUsersCannotUseMyForms() throws Exception {
        mvc.perform(signedIn(get(PATH), "Admin", "staff-1")).andExpect(status().isForbidden());
        mvc.perform(get(PATH).session(sessionFor(""))).andExpect(status().isForbidden());
        mvc.perform(get(PATH).session(sessionFor(null))).andExpect(status().isUnauthorized());
        verifyNoInteractions(assignments);
    }

    @Test
    void removedMotherCannotSeeForms() throws Exception {
        // Still signed in to Keycloak, but no longer in our users table
        when(users.findByOidcIssuerAndOidcSubject(ISSUER, "removed-mother")).thenReturn(Optional.empty());

        mvc.perform(signedIn(get(PATH), "Mother", "removed-mother"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(assignments);
    }

    // ----- helpers (all made-up data) -----

    private static FormAssignment assignment() {
        Form form = new Form();
        form.setId(42L);
        form.setName("Synthetic check-in");
        form.setDescription("Demo form");
        form.setFormContent("{\"questions\":[{\"id\":\"q1\",\"label\":\"How are you?\",\"type\":\"longText\",\"required\":true}]}");

        FormAssignment assignment = new FormAssignment(form, mother(), staff(), LocalDate.parse("2026-12-20"), Instant.now());
        ReflectionTestUtils.setField(assignment, "id", 7L);
        return assignment;
    }

    private static Parent otherMother() {
        Parent other = new Parent();
        ReflectionTestUtils.setField(other, "id", OTHER_MOTHER_ID);
        other.setName("Other Synthetic Mother");
        return other;
    }
}
