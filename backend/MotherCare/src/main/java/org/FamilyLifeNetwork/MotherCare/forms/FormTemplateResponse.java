package org.FamilyLifeNetwork.MotherCare.forms;

import java.util.List;

// What the backend sends back for a form (matches the frontend's Form type)
public record FormTemplateResponse(
        String id,
        String title,
        String description,
        List<FormQuestion> questions
) {}