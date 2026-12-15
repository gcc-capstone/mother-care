package org.FamilyLifeNetwork.MotherCare.auth;

import com.autoauth.config.AutoAuthCorsCustomizer;
import com.autoauth.config.AutoAuthCsrfCustomizer;
import jakarta.servlet.Filter;
import org.FamilyLifeNetwork.MotherCare.resource.CreateResourceRequest;
import org.FamilyLifeNetwork.MotherCare.resource.Resource;
import org.FamilyLifeNetwork.MotherCare.resource.ResourceController;
import org.FamilyLifeNetwork.MotherCare.resource.ResourceService;
import org.FamilyLifeNetwork.MotherCare.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@WebAppConfiguration
@ContextConfiguration(classes = ResourceEndpointTests.TestConfig.class)
class ResourceEndpointTests {
    private static final String PATH = "/mother-care/api/v1/resources";
    private static final String BODY = """
            {"name":"Synthetic resource","category":["CLOTHING"],"countiesServed":["BEAVER"]}
            """;

    @Autowired WebApplicationContext context;
    @Autowired ResourceService service;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        reset(service);
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .build();
    }

    @Test
    void adminCanCreateResourceWithCsrfToken() throws Exception {
        Resource saved = new Resource();
        saved.setName("Synthetic resource");
        saved.setId(42L);
        when(service.createResource(any(CreateResourceRequest.class))).thenReturn(saved);

        mvc.perform(createRequest("Admin", true).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost" + PATH + "/42"))
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.name").value("Synthetic resource"));
    }

    @Test
    void motherCannotCreateResourceEvenWithCsrfToken() throws Exception {
        mvc.perform(createRequest("Mother", true).content(BODY))
                .andExpect(status().isForbidden());
        verifyNoInteractions(service);
    }

    @Test
    void authenticatedUserWithoutAppRolesCannotCreateResource() throws Exception {
        mvc.perform(createRequest("", true).content(BODY))
                .andExpect(status().isForbidden());
        verifyNoInteractions(service);
    }

    @Test
    void anonymousCannotCreateResourceEvenWithCsrfToken() throws Exception {
        mvc.perform(createRequest(null, true).content(BODY))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(service);
    }

    @Test
    void adminCannotCreateResourceWithoutCsrfToken() throws Exception {
        mvc.perform(createRequest("Admin", false).content(BODY))
                .andExpect(status().isForbidden());
        verifyNoInteractions(service);
    }

    @Test
    void invalidEnumReturnsBadRequest() throws Exception {
        mvc.perform(createRequest("Admin", true).content(BODY.replace("CLOTHING", "INVALID")))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void motherCanStillListResources() throws Exception {
        when(service.getResources()).thenReturn(List.of());
        mvc.perform(get(PATH).session(sessionFor("Mother")))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    private MockHttpServletRequestBuilder createRequest(String role, boolean withCsrf) {
        MockHttpSession session = sessionFor(role);
        var request = post(PATH).session(session).contentType(MediaType.APPLICATION_JSON);
        if (withCsrf) {
            var repository = new HttpSessionCsrfTokenRepository();
            var tokenRequest = new MockHttpServletRequest();
            tokenRequest.setSession(session);
            var token = repository.generateToken(tokenRequest);
            repository.saveToken(token, tokenRequest, null);
            new XorCsrfTokenRequestAttributeHandler().handle(
                    tokenRequest, new MockHttpServletResponse(), () -> token);
            var maskedToken = (CsrfToken) tokenRequest.getAttribute(CsrfToken.class.getName());
            request.header(maskedToken.getHeaderName(), maskedToken.getToken());
        }
        return request;
    }

    private MockHttpSession sessionFor(String role) {
        MockHttpSession session = new MockHttpSession();
        if (role != null) {
            var authentication = UsernamePasswordAuthenticationToken.authenticated(
                    "synthetic-user", null, role.isEmpty() ? List.of()
                            : List.of(new SimpleGrantedAuthority("ROLE_" + role)));
            session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                    new SecurityContextImpl(authentication));
        }
        return session;
    }

    @Configuration(proxyBeanMethods = false)
    @EnableWebMvc
    @EnableWebSecurity
    @Import({KeycloakSecurityConfig.class, ResourceController.class})
    static class TestConfig {
        @Bean ResourceService resourceService() { return mock(ResourceService.class); }
        @Bean UserRepository userRepository() { return mock(UserRepository.class); }
        // Keep default Spring CSRF behavior without loading AutoAuth or a database.
        @Bean AutoAuthCsrfCustomizer csrf() { return mock(AutoAuthCsrfCustomizer.class); }
        @Bean AutoAuthCorsCustomizer cors() { return mock(AutoAuthCorsCustomizer.class); }
        @Bean ClientRegistrationRepository clients() {
            return new InMemoryClientRegistrationRepository(ClientRegistration.withRegistrationId("keycloak")
                    .clientId("synthetic-client")
                    .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                    .redirectUri("http://localhost/login/oauth2/code/keycloak")
                    .authorizationUri("https://identity.example.invalid/authorize")
                    .tokenUri("https://identity.example.invalid/token")
                    .jwkSetUri("https://identity.example.invalid/keys")
                    .build());
        }
    }
}
