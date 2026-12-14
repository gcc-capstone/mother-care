package org.FamilyLifeNetwork.MotherCare.resource;

import org.FamilyLifeNetwork.MotherCare.parent.ParentRepository;
import org.FamilyLifeNetwork.MotherCare.user.User;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
class ResourceAssignmentService {
    private final ResourceAssignmentRepository assignments;

    private final ParentRepository parents;
    private final ResourceRepository resources;

    ResourceAssignmentService(ResourceAssignmentRepository assignments, ParentRepository parents,
                              ResourceRepository resources) {
        this.assignments = assignments;
        this.parents = parents;
        this.resources = resources;
    }

    List<ResourceAssignmentResponse> findForParent(UUID parentId) {
        return assignments.findAllByParent_Id(parentId).stream()
                .map(ResourceAssignmentResponse::from).toList();
    }

    @Transactional
    Optional<ResourceAssignmentResponse> assign(UUID parentId, Long resourceId, User staff) {
        var parent = parents.findForAssignmentById(parentId);
        var resource = resources.findById(resourceId);
        if (parent.isEmpty() || resource.isEmpty()) {
            return Optional.empty();
        }
        var assignment = assignments.findByParent_IdAndResource_Id(parentId, resourceId)
                .orElseGet(() -> assignments.save(new ResourceAssignment(parent.get(), resource.get(), staff, Instant.now())));
        return Optional.of(ResourceAssignmentResponse.from(assignment));
    }

    AssignmentOptions options() {
        var parentOptions = parents.findAll(Sort.by("name", "id")).stream()
                .map(parent -> new ParentOption(parent.getId(), parent.getName())).toList();
        var resourceOptions = resources.findAll(Sort.by("name", "id")).stream()
                .map(resource -> new ResourceOption(resource.getId(), resource.getName())).toList();
        return new AssignmentOptions(parentOptions, resourceOptions);
    }

    record AssignmentOptions(List<ParentOption> parents, List<ResourceOption> resources) {}
    record ParentOption(UUID id, String name) {}
    record ResourceOption(Long id, String name) {}
}
