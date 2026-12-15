package org.FamilyLifeNetwork.MotherCare.goal;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.ZoneOffset;
import java.util.Date;
import java.util.List;

@Service
public class GoalService {
    private final GoalRepository goalRepository;

    public GoalService(GoalRepository goalRepository) {
        this.goalRepository = goalRepository;
    }

    public List<Goal> getGoals() {
        return goalRepository.findAll();
    }

    public Goal getGoalById(Long id) {
        return goalRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Goal not found"));
    }

    @Transactional
    public Goal createGoal(GoalRequest request) {
        validateRequest(request);
        Goal goal = new Goal();
        applyFields(goal, request);
        return goalRepository.save(goal);
    }

    @Transactional
    public Goal updateGoal(Long id, GoalRequest request) {
        validateRequest(request);
        Goal goal = getGoalById(id);
        applyFields(goal, request);
        return goalRepository.save(goal);
    }

    private static void validateRequest(GoalRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Goal body is required");
        }
        requireText(request.name(), "name");
        requireText(request.description(), "description");
        requireText(request.frequency(), "frequency");
        requireText(request.reminderFrequency(), "reminderFrequency");
        if (request.category() == null || request.dueDate() == null
                || request.assignedDate() == null || request.completed() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "category, dueDate, assignedDate, and completed are required");
        }
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank() || value.length() > 512) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    field + " must contain between 1 and 512 characters and cannot be blank");
        }
    }

    private static void applyFields(Goal goal, GoalRequest request) {
        goal.setName(request.name());
        goal.setCategory(request.category());
        goal.setDescription(request.description());
        goal.setFrequency(request.frequency());
        goal.setReminderFrequency(request.reminderFrequency());
        goal.setDueDate(Date.from(request.dueDate().atStartOfDay(ZoneOffset.UTC).toInstant()));
        goal.setAssignedDate(Date.from(request.assignedDate().atStartOfDay(ZoneOffset.UTC).toInstant()));
        goal.setCompleted(request.completed());
    }
}
