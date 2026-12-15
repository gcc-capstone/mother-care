package org.FamilyLifeNetwork.MotherCare.goal;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

public record GoalResponse(Long id, String title, String description, LocalDate dueDate, boolean completed) {
    static GoalResponse from(Goal goal) {
        var dueDate = Instant.ofEpochMilli(goal.getDueDate().getTime())
                .atOffset(ZoneOffset.UTC).toLocalDate();
        return new GoalResponse(goal.getId(), goal.getName(), goal.getDescription(), dueDate, goal.isCompleted());
    }
}
