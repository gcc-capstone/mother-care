package org.FamilyLifeNetwork.MotherCare.goal;

import java.time.LocalDate;

public record GoalRequest(
        String name,
        GoalCategories category,
        String description,
        String frequency,
        String reminderFrequency,
        LocalDate dueDate,
        LocalDate assignedDate,
        Boolean completed
) {}
