package org.FamilyLifeNetwork.MotherCare.resource;

import org.FamilyLifeNetwork.MotherCare.parent.Parent;
import org.FamilyLifeNetwork.MotherCare.user.UserRepository;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/mother-care/api/v1")
class ResourceAssignmentController {
    private final ResourceAssignmentService service;
    private final UserRepository users;

    ResourceAssignmentController(ResourceAssignmentService service, UserRepository users) {
        this.service = service;
        this.users = users;
    }

    @GetMapping("/me/resource-assignments")
    ResponseEntity<List<ResourceAssignmentResponse>> mine(@AuthenticationPrincipal OidcUser oidc) {
        var parent = users.findByOidcIssuerAndOidcSubject(
                        oidc.getIdToken().getIssuer().toExternalForm(), oidc.getSubject())
                .filter(Parent.class::isInstance)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.findForParent(parent.getId()));
    }

    @GetMapping("/resource-assignment-options")
    ResponseEntity<ResourceAssignmentService.AssignmentOptions> options() {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.options());
    }
}
