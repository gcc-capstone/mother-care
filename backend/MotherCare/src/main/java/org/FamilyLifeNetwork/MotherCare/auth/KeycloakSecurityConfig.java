package org.FamilyLifeNetwork.MotherCare.auth;

import com.autoauth.config.AutoAuthCorsCustomizer;
import com.autoauth.config.AutoAuthCsrfCustomizer;
import org.FamilyLifeNetwork.MotherCare.user.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.HttpSessionOAuth2AuthorizedClientRepository;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestCustomizers;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizedClientRepository;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

import java.net.URI;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Configuration(proxyBeanMethods = false)
class KeycloakSecurityConfig {
    private static final String KEYCLOAK_LOGIN = "/oauth2/authorization/keycloak";
    private static final String MOTHER_LOGIN = "/auth/start/mother";
    private static final String ADMIN_LOGIN = "/auth/start/admin";

    @Bean
    OAuth2AuthorizedClientRepository authorizedClients() {
        return new HttpSessionOAuth2AuthorizedClientRepository();
    }

    @Bean
    OAuth2UserService<OidcUserRequest, OidcUser> linkedKeycloakUser(UserRepository users){
        var delegate = new OidcUserService();

        return request -> {
            var oidc = delegate.loadUser(request);
            var claimedRoles = oidc.getIdToken().getClaimAsStringList("mothercare_roles");

            var roles = claimedRoles == null ? List.<String>of() : claimedRoles.stream().filter(role -> "Mother".equals(role) || "Admin".equals(role)).distinct().toList();

            if (roles.isEmpty()) {
                throw new OAuth2AuthenticationException(
                        new OAuth2Error("access_denied"),
                        "The Keycloak account has no MotherCare role"
                );
            }

            users.createProfileIfMissing(
                    UUID.randomUUID(),
                    oidc.getIdToken().getIssuer().toExternalForm(),
                    oidc.getSubject()
            );

            Set<GrantedAuthority> authorities = new HashSet<>(oidc.getAuthorities());

            roles.forEach(role -> authorities.add(new SimpleGrantedAuthority("ROLE_" + role)));

            return new DefaultOidcUser(authorities, oidc.getIdToken(), oidc.getUserInfo());
        };
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AutoAuthCsrfCustomizer csrf,
            AutoAuthCorsCustomizer cors,
            ClientRegistrationRepository clients,
            OAuth2AuthorizedClientRepository authorizedClients,
            OAuth2UserService<OidcUserRequest, OidcUser> linkedKeycloakUser
    ) throws Exception {
        var resolver = new DefaultOAuth2AuthorizationRequestResolver(clients, "/oauth2/authorization");
        resolver.setAuthorizationRequestCustomizer(OAuth2AuthorizationRequestCustomizers.withPkce());

        var paths = PathPatternRequestMatcher.withDefaults();
        var api = paths.matcher("/mother-care/api/v1/**");
        var loginPaths = Set.of(MOTHER_LOGIN, ADMIN_LOGIN, "/swagger-ui.html", "/swagger-ui/index.html");
        var loginEntries = new OrRequestMatcher(loginPaths.stream()
                .<RequestMatcher>map(path -> paths.matcher(HttpMethod.GET, path))
                .toList());
        var loginRequestCache = new HttpSessionRequestCache();
        loginRequestCache.setRequestMatcher(loginEntries);
        loginRequestCache.setMatchingRequestParameterName(null);

        return http
                .csrf(csrf)
                .cors(cors)
                .requestCache(cache -> cache.requestCache(loginRequestCache))
                .exceptionHandling(errors -> errors
                        .defaultAuthenticationEntryPointFor(
                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED), api)
                        .defaultAuthenticationEntryPointFor(
                                new LoginUrlAuthenticationEntryPoint(KEYCLOAK_LOGIN), loginEntries))
                .authorizeHttpRequests(routes -> routes
                        .requestMatchers(HttpMethod.GET, "/autoauth/csrf").permitAll()
                        .requestMatchers(KEYCLOAK_LOGIN, "/login/oauth2/code/keycloak").permitAll()
                        .requestMatchers(HttpMethod.GET, MOTHER_LOGIN).hasRole("Mother")

                        .requestMatchers(HttpMethod.GET, ADMIN_LOGIN).hasRole("Admin")
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").hasRole("Admin")
                        .requestMatchers("/mother-care/api/v1/me/resource-assignments",
                                "/mother-care/api/v1/me/goals").hasRole("Mother")
                        .requestMatchers("/mother-care/api/v1/me/forms", "/mother-care/api/v1/me/forms/**").hasRole("Mother")
                        .requestMatchers("/mother-care/api/v1/resource-assignment-options",
                                "/mother-care/api/v1/mothers/{motherId}/resource-assignments").hasRole("Admin")
                        .requestMatchers("/mother-care/api/v1/goal-assignment-options",
                                "/mother-care/api/v1/mothers/{motherId}/goals").hasRole("Admin")
                        .requestMatchers(HttpMethod.POST, "/mother-care/api/v1/resources").hasRole("Admin")
                        .requestMatchers(HttpMethod.PUT, "/mother-care/api/v1/resources/*").hasRole("Admin")
                        .requestMatchers("/mother-care/api/v1/goals", "/mother-care/api/v1/goals/**").hasRole("Admin")
                        .requestMatchers("/mother-care/api/v1/forms", "/mother-care/api/v1/forms/**").hasRole("Admin")
                        .anyRequest().hasAnyRole("Mother", "Admin"))
                .oauth2Login(login -> login
                        .authorizedClientRepository(authorizedClients)
                        .authorizationEndpoint(endpoint -> endpoint.authorizationRequestResolver(resolver))
                        .userInfoEndpoint(endpoint -> endpoint.oidcUserService(linkedKeycloakUser))
                        .successHandler((request, response, authentication) -> {
                            var savedRequest = loginRequestCache.getRequest(request, response);
                            loginRequestCache.removeRequest(request, response);

                            String contextPath = request.getContextPath();
                            String savedPath = savedRequest == null
                                    ? ""
                                    : URI.create(savedRequest.getRedirectUrl()).getRawPath();
                            String destination = loginPaths.stream()
                                    .map(path -> contextPath + path)
                                    .filter(savedPath::equals)
                                    .findFirst()
                                    .orElseGet(() -> {
                                        boolean isMother = authentication.getAuthorities().stream()
                                                .anyMatch(authority ->
                                                        "ROLE_Mother".equals(authority.getAuthority()));
                                        return contextPath + (isMother ? MOTHER_LOGIN : ADMIN_LOGIN);
                                    });
                            response.sendRedirect(destination);
                        }))
                .build();
    }
}
