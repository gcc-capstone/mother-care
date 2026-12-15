package org.FamilyLifeNetwork.MotherCare.forms;

import java.time.LocalDate;
import java.util.UUID;

// What the admin app sends to assign a form
public record AssignFormRequest(
        UUID motherId,
        LocalDate dueDate
) {}