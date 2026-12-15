package org.FamilyLifeNetwork.MotherCare.goal;

import org.FamilyLifeNetwork.MotherCare.parent.Parent;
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

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/mother-care/api/v1")
class GoalAssignmentController {
    private final GoalAssignmentService service;
    private final UserRepository users;

    GoalAssignmentController(GoalAssignmentService service, UserRepository users) {
        this.service = service;
        this.users = users;
    }

    @GetMapping("/me/goals")
    ResponseEntity<List<GoalResponse>> mine(@AuthenticationPrincipal OidcUser oidc) {
        var parent = users.findByOidcIssuerAndOidcSubject(
                        oidc.getIdToken().getIssuer().toExternalForm(), oidc.getSubject())
                .filter(Parent.class::isInstance)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.findForParent(parent.getId()));
    }

    @GetMapping("/goal-assignment-options")
    ResponseEntity<GoalAssignmentService.AssignmentOptions> options() {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.options());
    }

    @PostMapping("/mothers/{motherId}/goals")
    ResponseEntity<GoalResponse> assign(@PathVariable("motherId") UUID motherId,
            @RequestBody AssignGoalRequest request, @AuthenticationPrincipal OidcUser oidc) {
        if (request.templateId() == null || request.templateId() <= 0 || request.dueDate() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A template ID and due date are required");
        }
        var staff = users.findByOidcIssuerAndOidcSubject(
                        oidc.getIdToken().getIssuer().toExternalForm(), oidc.getSubject())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
        var saved = service.assign(motherId, request.templateId(), request.dueDate(), staff)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(saved);
    }

    record AssignGoalRequest(Long templateId, LocalDate dueDate) {}
}
