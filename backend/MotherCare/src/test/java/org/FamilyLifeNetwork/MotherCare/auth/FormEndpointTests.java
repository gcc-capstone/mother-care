package org.FamilyLifeNetwork.MotherCare.auth;

import jakarta.servlet.Filter;
import org.FamilyLifeNetwork.MotherCare.forms.Form;
import org.FamilyLifeNetwork.MotherCare.forms.FormRepository;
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

import static org.FamilyLifeNetwork.MotherCare.auth.ResourceEndpointTests.sessionFor;
import static org.FamilyLifeNetwork.MotherCare.auth.ResourceEndpointTests.writeRequest;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@WebAppConfiguration
@ContextConfiguration(classes = ResourceEndpointTests.TestConfig.class)
class FormEndpointTests {
    private static final String PATH = "/mother-care/api/v1/forms";

    // A made-up form, in the same JSON the admin app sends
    private static final String BODY = """
            {"title":"Synthetic check-in","description":"Demo form",
             "questions":[{"id":"q1","label":"How are you?","type":"longText","required":true},
                          {"id":"q2","label":"Best time?","type":"multipleChoice","required":false,
                           "options":["Morning","Evening"]}]}
            """;

    @Autowired WebApplicationContext context;
    @Autowired FormRepository repository;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        reset(repository);
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .build();
    }

    @Test
    void adminCanListFormsAndReadOneForm() throws Exception {
        Form form = fixture();
        when(repository.findAll()).thenReturn(List.of(form));
        when(repository.findById(42L)).thenReturn(Optional.of(form));

        mvc.perform(get(PATH).session(sessionFor("Admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("42"))
                .andExpect(jsonPath("$[0].title").value("Synthetic check-in"));
        mvc.perform(get(PATH + "/42").session(sessionFor("Admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.questions[0].label").value("How are you?"))
                .andExpect(jsonPath("$.questions[1].options[1]").value("Evening"));
    }

    @Test
    void nonAdminsCannotReadOrWriteForms() throws Exception {
        // "Mother" and "" (no role) are signed in but not admins: 403. null is signed out: 401.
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
    void placeholderFormContentShowsNoQuestions() throws Exception {
        Form form = fixture();
        form.setFormContent("{\"question1\": \"answer1\"}");
        when(repository.findById(42L)).thenReturn(Optional.of(form));

        mvc.perform(get(PATH + "/42").session(sessionFor("Admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.questions").isEmpty());
    }

    @Test
    void adminCanCreateForm() throws Exception {
        when(repository.save(any(Form.class))).thenAnswer(invocation -> {
            Form form = invocation.getArgument(0);
            form.setId(42L);
            return form;
        });

        mvc.perform(writeRequest(post(PATH), "Admin", true).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost" + PATH + "/42"))
                .andExpect(jsonPath("$.id").value("42"))
                .andExpect(jsonPath("$.questions[1].type").value("multipleChoice"));
    }

    @Test
    void adminCanUpdateForm() throws Exception {
        when(repository.findById(42L)).thenReturn(Optional.of(fixture()));
        when(repository.save(any(Form.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mvc.perform(writeRequest(put(PATH + "/42"), "Admin", true)
                        .content(BODY.replace("Synthetic check-in", "Updated check-in")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("42"))
                .andExpect(jsonPath("$.title").value("Updated check-in"));
    }

    @Test
    void incompleteFormsReturnBadRequest() throws Exception {
        for (String body : List.of(
                BODY.replace("Synthetic check-in", " "),          // blank title
                BODY.replace("How are you?", ""),                 // blank question text
                BODY.replace("longText", "essay"),                // unknown question type
                BODY.replace("\"Morning\",", ""))) {              // only one option
            mvc.perform(writeRequest(post(PATH), "Admin", true).content(body))
                    .andExpect(status().isBadRequest());
        }
        verifyNoInteractions(repository);
    }

    @Test
    void missingFormReturnsNotFound() throws Exception {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        mvc.perform(get(PATH + "/42").session(sessionFor("Admin")))
                .andExpect(status().isNotFound());
        mvc.perform(writeRequest(put(PATH + "/42"), "Admin", true).content(BODY))
                .andExpect(status().isNotFound());
        verify(repository, never()).save(any(Form.class));
    }


    // A made-up form row, as it would come out of the database
    private Form fixture() {
        Form form = new Form();
        form.setId(42L);
        form.setName("Synthetic check-in");
        form.setDescription("Demo form");
        form.setFormContent("""
                {"questions":[{"id":"q1","label":"How are you?","type":"longText","required":true},
                              {"id":"q2","label":"Best time?","type":"multipleChoice","required":false,
                               "options":["Morning","Evening"]}]}
                """);
        return form;
    }
}