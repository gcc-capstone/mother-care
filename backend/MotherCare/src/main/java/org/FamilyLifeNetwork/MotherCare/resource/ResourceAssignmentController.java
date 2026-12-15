package org.FamilyLifeNetwork.MotherCare.resource;

import org.FamilyLifeNetwork.MotherCare.parent.Parent;
import org.FamilyLifeNetwork.MotherCare.user.User;
import org.FamilyLifeNetwork.MotherCare.user.UserRepository;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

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
        var parent = findLocalUser(oidc).filter(Parent.class::isInstance)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.findForParent(parent.getId()));
    }

    @GetMapping("/resource-assignment-options")
    ResponseEntity<ResourceAssignmentService.AssignmentOptions> options() {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.options());
    }

    @PostMapping("/mothers/{motherId}/resource-assignments")
    ResponseEntity<ResourceAssignmentResponse> assign(@PathVariable("motherId") UUID motherId,
            @RequestBody AssignResourceRequest request, @AuthenticationPrincipal OidcUser oidc) {
        var staff = findLocalUser(oidc).orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
        if (request.resourceId() == null || request.resourceId() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A valid resource ID is required");
        }
        var saved = service.assign(motherId, request.resourceId(), staff)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(saved);
    }

    record AssignResourceRequest(Long resourceId) {}

    private Optional<User> findLocalUser(OidcUser oidc) {
        return users.findByOidcIssuerAndOidcSubject(
                oidc.getIdToken().getIssuer().toExternalForm(), oidc.getSubject());
    }
}
