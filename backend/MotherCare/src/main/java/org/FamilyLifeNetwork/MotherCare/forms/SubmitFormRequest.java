package org.FamilyLifeNetwork.MotherCare.forms;

import java.util.Map;

// What the mother app sends when she submits: her answers, matched by question id
public record SubmitFormRequest(
        Map<String, String> answers
) {}