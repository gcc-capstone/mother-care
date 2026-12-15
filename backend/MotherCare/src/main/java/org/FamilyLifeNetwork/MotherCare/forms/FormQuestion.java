package org.FamilyLifeNetwork.MotherCare.forms;

import java.util.List;

// One question on a form, in the same shape as the frontend's FormQuestion type
public record FormQuestion(
        String id,
        String label,
        String type,
        boolean required,
        List<String> options
) {}