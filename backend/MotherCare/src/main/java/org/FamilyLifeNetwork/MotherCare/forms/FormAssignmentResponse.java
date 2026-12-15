package org.FamilyLifeNetwork.MotherCare.forms;

// What the backend sends back after assigning (matches the admin app's FormAssignment type)
public record FormAssignmentResponse(
        String id,
        String formId,
        String motherId,
        String dueDate,
        String status
) {}