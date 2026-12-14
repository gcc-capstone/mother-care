package org.FamilyLifeNetwork.MotherCare.resource;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
class ResourceAssignmentService {
    private final ResourceAssignmentRepository assignments;

    ResourceAssignmentService(ResourceAssignmentRepository assignments) {
        this.assignments = assignments;
    }

    List<ResourceAssignmentResponse> findForParent(UUID parentId) {
        return assignments.findAllByParent_Id(parentId).stream()
                .map(ResourceAssignmentResponse::from).toList();
    }
}
