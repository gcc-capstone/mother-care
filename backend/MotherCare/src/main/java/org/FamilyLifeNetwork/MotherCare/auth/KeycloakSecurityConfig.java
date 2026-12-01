package org.FamilyLifeNetwork.MotherCare.auth;

import com.autoauth.config.AutoAuthCorsCustomizer;
import com.autoauth.config.AutoAuthCsrfCustomizer;
import org.FamilyLifeNetwork.MotherCare.user.UserRepository;
import org.springframework.beans.factory.annotation.Value;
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
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

import java.util.HashSet;
import java.util.Set;

@Configuration(proxyBeanMethods = false)
class KeycloakSecurityConfig {
    @Bean
    OAuth2AuthorizedClientRepository authorizedClients() {
        return new HttpSessionOAuth2AuthorizedClientRepository();
    }

    @Bean
    OAuth2UserService<OidcUserRequest, OidcUser> linkedKeycloakUser(UserRepository users) {
        var delegate = new OidcUserService();
        return request -> {
            var oidc = delegate.loadUser(request);
            var issuer = oidc.getIdToken().getIssuer().toExternalForm();
            users.findByOidcIssuerAndOidcSubjectAndEnabledTrue(issuer, oidc.getSubject())
                    .orElseThrow(() -> new OAuth2AuthenticationException(
                            new OAuth2Error("access_denied"),
                            "No enabled MotherCare account is linked to this identity"));

            Set<GrantedAuthority> authorities = new HashSet<>(oidc.getAuthorities());
            var roles = oidc.getIdToken().getClaimAsStringList("mothercare_roles");
            if (roles != null) {
                roles.stream().filter(Set.of("Mother", "Admin")::contains)
                        .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                        .forEach(authorities::add);
            }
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
            OAuth2UserService<OidcUserRequest, OidcUser> linkedKeycloakUser,
            @Value("${mothercare.auth.post-login-url}") String postLoginUrl
    ) throws Exception {
        var resolver = new DefaultOAuth2AuthorizationRequestResolver(clients, "/oauth2/authorization");
        resolver.setAuthorizationRequestCustomizer(OAuth2AuthorizationRequestCustomizers.withPkce());

        var api = PathPatternRequestMatcher.withDefaults().matcher("/mother-care/api/v1/**");
        return http
                .csrf(csrf)
                .cors(cors)
                .exceptionHandling(errors -> errors.defaultAuthenticationEntryPointFor(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED), api))
                .authorizeHttpRequests(routes -> routes
                        .requestMatchers(HttpMethod.GET, "/autoauth/csrf").permitAll()
                        .requestMatchers("/oauth2/authorization/keycloak", "/login/oauth2/code/keycloak").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").hasRole("Admin")
                        .anyRequest().hasAnyRole("Mother", "Admin"))
                .oauth2Login(login -> login
                        .authorizedClientRepository(authorizedClients)
                        .authorizationEndpoint(endpoint -> endpoint.authorizationRequestResolver(resolver))
                        .userInfoEndpoint(endpoint -> endpoint.oidcUserService(linkedKeycloakUser))
                        .defaultSuccessUrl(postLoginUrl, true))
                .build();
    }
}
