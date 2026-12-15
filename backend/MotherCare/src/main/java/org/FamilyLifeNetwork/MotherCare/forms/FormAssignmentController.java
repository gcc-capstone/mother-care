package org.FamilyLifeNetwork.MotherCare.forms;

import java.util.List;

import org.FamilyLifeNetwork.MotherCare.user.User;
import org.FamilyLifeNetwork.MotherCare.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/mother-care/api/v1")
public class FormAssignmentController {
    private final FormAssignmentService service;
    private final UserRepository users;

    public FormAssignmentController(FormAssignmentService service, UserRepository users) {
        this.service = service;
        this.users = users;
    }

    // Admin: the mothers to choose from
    @GetMapping("/forms/mother-options")
    public List<MotherOption> motherOptions() {
        return service.motherOptions();
    }

    // Admin: assign this form to a mother
    @PostMapping("/forms/{formId}/assignments")
    public FormAssignmentResponse assign(@PathVariable("formId") Long formId,
                                         @RequestBody AssignFormRequest request,
                                         @AuthenticationPrincipal OidcUser oidc) {
        return service.assign(formId, request, signedInUser(oidc));
    }

    // Find the signed-in person's row in the users table (from their Keycloak sign-in)
    private User signedInUser(OidcUser oidc) {
        if (oidc == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        String issuer = oidc.getIdToken().getIssuer().toExternalForm();
        return users.findByOidcIssuerAndOidcSubject(issuer, oidc.getSubject())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
    }
}