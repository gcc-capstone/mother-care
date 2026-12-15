package org.FamilyLifeNetwork.MotherCare.auth;

import jakarta.servlet.Filter;
import org.FamilyLifeNetwork.MotherCare.forms.Form;
import org.FamilyLifeNetwork.MotherCare.forms.FormAssignment;
import org.FamilyLifeNetwork.MotherCare.forms.FormAssignmentRepository;
import org.FamilyLifeNetwork.MotherCare.forms.FormRepository;
import org.FamilyLifeNetwork.MotherCare.parent.Parent;
import org.FamilyLifeNetwork.MotherCare.parent.ParentRepository;
import org.FamilyLifeNetwork.MotherCare.user.User;
import org.FamilyLifeNetwork.MotherCare.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.FamilyLifeNetwork.MotherCare.auth.ResourceEndpointTests.writeRequest;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@WebAppConfiguration
@ContextConfiguration(classes = ResourceEndpointTests.TestConfig.class)
class FormAssignmentEndpointTests {
    private static final String ISSUER = "https://identity.example.invalid/realms/synthetic";
    private static final UUID STAFF_ID = UUID.fromString("00000000-0000-0000-0000-00000000000a");
    private static final UUID MOTHER_ID = UUID.fromString("00000000-0000-0000-0000-00000000000b");

    @Autowired WebApplicationContext context;
    @Autowired FormRepository forms;
    @Autowired FormAssignmentRepository assignments;
    @Autowired ParentRepository parents;
    @Autowired UserRepository users;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        reset(forms, assignments, parents, users);
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .build();
    }

    @Test
    void adminCanListMothers() throws Exception {
        when(parents.findAll(any(Sort.class))).thenReturn(List.of(mother()));

        mvc.perform(signedIn(get("/mother-care/api/v1/forms/mother-options"), "Admin", "staff-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(MOTHER_ID.toString()))
                .andExpect(jsonPath("$[0].name").value("Synthetic Mother"));
    }

    @Test
    void adminCanAssignAFormToAMother() throws Exception {
        User staff = staff();
        when(users.findByOidcIssuerAndOidcSubject(ISSUER, "staff-1")).thenReturn(Optional.of(staff));
        when(forms.findById(42L)).thenReturn(Optional.of(form()));
        when(parents.findById(MOTHER_ID)).thenReturn(Optional.of(mother()));
        when(assignments.save(any(FormAssignment.class))).thenAnswer(call -> {
            FormAssignment saved = call.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 7L); // the database would number it
            return saved;
        });

        mvc.perform(signedIn(post("/mother-care/api/v1/forms/42/assignments"), "Admin", "staff-1")
                        .content(assignBody(MOTHER_ID.toString(), "2026-12-20")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("7"))
                .andExpect(jsonPath("$.formId").value("42"))
                .andExpect(jsonPath("$.motherId").value(MOTHER_ID.toString()))
                .andExpect(jsonPath("$.dueDate").value("2026-12-20"))
                .andExpect(jsonPath("$.status").value("Assigned"));

        // It records which staff member assigned it
        ArgumentCaptor<FormAssignment> saved = ArgumentCaptor.forClass(FormAssignment.class);
        verify(assignments).save(saved.capture());
        assertEquals(staff, saved.getValue().getAssignedBy());
    }

    @Test
    void assigningNeedsAMotherAndADueDate() throws Exception {
        when(users.findByOidcIssuerAndOidcSubject(ISSUER, "staff-1")).thenReturn(Optional.of(staff()));

        mvc.perform(signedIn(post("/mother-care/api/v1/forms/42/assignments"), "Admin", "staff-1")
                        .content("{\"dueDate\":\"2026-12-20\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(signedIn(post("/mother-care/api/v1/forms/42/assignments"), "Admin", "staff-1")
                        .content("{\"motherId\":\"" + MOTHER_ID + "\"}"))
                .andExpect(status().isBadRequest());
        verify(assignments, never()).save(any());
    }

    @Test
    void assigningAMissingFormReturnsNotFound() throws Exception {
        when(users.findByOidcIssuerAndOidcSubject(ISSUER, "staff-1")).thenReturn(Optional.of(staff()));
        when(forms.findById(99L)).thenReturn(Optional.empty());

        mvc.perform(signedIn(post("/mother-care/api/v1/forms/99/assignments"), "Admin", "staff-1")
                        .content(assignBody(MOTHER_ID.toString(), "2026-12-20")))
                .andExpect(status().isNotFound());
        verify(assignments, never()).save(any());
    }

    @Test
    void mothersCannotAssignFormsOrSeeTheMothersList() throws Exception {
        mvc.perform(signedIn(get("/mother-care/api/v1/forms/mother-options"), "Mother", "mother-1"))
                .andExpect(status().isForbidden());
        mvc.perform(signedIn(post("/mother-care/api/v1/forms/42/assignments"), "Mother", "mother-1")
                        .content(assignBody(MOTHER_ID.toString(), "2026-12-20")))
                .andExpect(status().isForbidden());
        verifyNoInteractions(parents, assignments);
    }

    @Test
    void adminWithoutAUserRecordCannotAssign() throws Exception {
        when(users.findByOidcIssuerAndOidcSubject(ISSUER, "removed-staff")).thenReturn(Optional.empty());

        mvc.perform(signedIn(post("/mother-care/api/v1/forms/42/assignments"), "Admin", "removed-staff")
                        .content(assignBody(MOTHER_ID.toString(), "2026-12-20")))
                .andExpect(status().isForbidden());
        verify(assignments, never()).save(any());
    }

    // ----- helpers (all made-up data) -----

    // A request from someone signed in through Keycloak, with the given role and Keycloak id
    static MockHttpServletRequestBuilder signedIn(MockHttpServletRequestBuilder request, String role, String subject) {
        var idToken = OidcIdToken.withTokenValue("synthetic-token")
                .issuer(ISSUER)
                .subject(subject)
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(300))
                .build();
        var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role));
        var signIn = new OAuth2AuthenticationToken(new DefaultOidcUser(authorities, idToken), authorities, "keycloak");
        return writeRequest(request, role, true).with(mockRequest -> {
            mockRequest.getSession().setAttribute(
                    HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, new SecurityContextImpl(signIn));
            return mockRequest;
        });
    }

    private static String assignBody(String motherId, String dueDate) {
        return "{\"motherId\":\"" + motherId + "\",\"dueDate\":\"" + dueDate + "\"}";
    }

    static User staff() {
        User staff = new User();
        ReflectionTestUtils.setField(staff, "id", STAFF_ID);
        return staff;
    }

    static Parent mother() {
        Parent mother = new Parent();
        ReflectionTestUtils.setField(mother, "id", MOTHER_ID);
        mother.setName("Synthetic Mother");
        return mother;
    }

    static Form form() {
        Form form = new Form();
        form.setId(42L);
        form.setName("Synthetic check-in");
        form.setDescription("Demo form");
        form.setFormContent("{\"questions\":[]}");
        return form;
    }
}
