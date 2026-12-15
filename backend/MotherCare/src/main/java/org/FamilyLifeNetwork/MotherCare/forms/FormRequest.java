package org.FamilyLifeNetwork.MotherCare.forms;

import java.util.List;

// What the admin app sends when it creates or edits a form
public record FormRequest(
        String title,
        String description,
        List<FormQuestion> questions
) {}