package org.FamilyLifeNetwork.MotherCare.auth;

import org.FamilyLifeNetwork.MotherCare.user.UserRepository;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/mother-care/api/v1/auth")
public class AuthController {
    private final UserRepository users;

    public AuthController(UserRepository users) {
        this.users = users;
    }

    @GetMapping("/me")
    ResponseEntity<CurrentUser> me(@AuthenticationPrincipal OidcUser oidc, Authentication authentication) {
        var user = users.findByOidcIssuerAndOidcSubjectAndEnabledTrue(
                        oidc.getIdToken().getIssuer().toExternalForm(), oidc.getSubject())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
        var appRoles = Set.of("ROLE_Mother", "ROLE_Admin");
        var roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(appRoles::contains)
                .map(role -> role.substring("ROLE_".length()))
                .sorted()
                .toList();
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(new CurrentUser(user.getId(), oidc.getPreferredUsername(), roles));
    }

    @GetMapping("/secure-test")
    public ResponseEntity<String> secureTest() {
        return ResponseEntity.ok("Authenticated MotherCare session");
    }

    record CurrentUser(UUID id, String username, List<String> roles) {}
}
