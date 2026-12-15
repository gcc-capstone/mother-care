package org.FamilyLifeNetwork.MotherCare.resource;

import java.time.Instant;

public record ResourceAssignmentResponse(
        Long id,
        Long resourceId,
        String resourceName,
        Instant assignedAt
) {
    static ResourceAssignmentResponse from(ResourceAssignment assignment) {
        var resource = assignment.getResource();
        return new ResourceAssignmentResponse(
                assignment.getId(),
                resource.getId(),
                resource.getName(),
                assignment.getAssignedAt()
        );
    }
}
