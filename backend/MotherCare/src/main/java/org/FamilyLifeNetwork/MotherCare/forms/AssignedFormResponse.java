package org.FamilyLifeNetwork.MotherCare.forms;

// One form assigned to the signed-in mother (matches the mother app's AssignedForm type)
public record AssignedFormResponse(
        String assignmentId,
        FormTemplateResponse form,
        String dueDate,
        String status
) {}