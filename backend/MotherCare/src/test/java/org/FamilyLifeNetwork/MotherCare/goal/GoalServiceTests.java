package org.FamilyLifeNetwork.MotherCare.goal;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class GoalServiceTests {
    private final GoalRepository repository = mock(GoalRepository.class);
    private final GoalService service = new GoalService(repository);
    private final LocalDate dueDate = LocalDate.of(2027, 1, 15);
    private final LocalDate assignedDate = LocalDate.of(2026, 12, 15);

    @Test
    void returnsAvailableGoalsAndEmptyList() {
        Goal goal = new Goal();
        when(repository.findAll()).thenReturn(List.of(goal)).thenReturn(List.of());

        assertEquals(List.of(goal), service.getGoals());
        assertEquals(List.of(), service.getGoals());
    }

    @Test
    void returnsRequestedGoal() {
        Goal goal = new Goal();
        when(repository.findById(42L)).thenReturn(Optional.of(goal));

        assertSame(goal, service.getGoalById(42L));
    }

    @Test
    void missingGoalReturnsNotFound() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.getGoalById(42L));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }

    @Test
    void createsGoalWithAllFieldsAndGeneratedId() {
        GoalRequest request = validRequest(false);
        when(repository.save(any(Goal.class))).thenAnswer(invocation -> {
            Goal goal = invocation.getArgument(0);
            assertNull(goal.getId());
            goal.setId(42L);
            return goal;
        });

        Goal result = service.createGoal(request);

        assertEquals(42L, result.getId());
        assertFields(request, result);
    }

    @Test
    void updatesExistingGoalAndPreservesId() {
        Goal existing = new Goal();
        existing.setId(42L);
        existing.setName("Old goal");
        existing.setCategory(GoalCategories.FOOD);
        existing.setDescription("Old description");
        existing.setFrequency("Once");
        existing.setReminderFrequency("Once");
        existing.setAssignedDate(new Date(0));
        existing.setDueDate(new Date(0));
        when(repository.findById(42L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);
        GoalRequest request = validRequest(true);

        Goal result = service.updateGoal(42L, request);

        assertSame(existing, result);
        assertEquals(42L, result.getId());
        assertFields(request, result);
        verify(repository).save(existing);
    }

    @Test
    void missingUpdateReturnsNotFoundWithoutCreatingGoal() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.updateGoal(42L, validRequest(false)));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
        verify(repository, never()).save(any(Goal.class));
    }

    @Test
    void invalidCreateAndUpdateDoNotAccessRepository() {
        GoalRequest valid = validRequest(false);
        assertInvalid(null);
        for (String invalid : new String[]{null, " ", "x".repeat(513)}) {
            assertInvalid(new GoalRequest(invalid, valid.category(), valid.description(), valid.frequency(),
                    valid.reminderFrequency(), dueDate, assignedDate, false));
            assertInvalid(new GoalRequest(valid.name(), valid.category(), invalid, valid.frequency(),
                    valid.reminderFrequency(), dueDate, assignedDate, false));
            assertInvalid(new GoalRequest(valid.name(), valid.category(), valid.description(), invalid,
                    valid.reminderFrequency(), dueDate, assignedDate, false));
            assertInvalid(new GoalRequest(valid.name(), valid.category(), valid.description(), valid.frequency(),
                    invalid, dueDate, assignedDate, false));
        }
        assertInvalid(new GoalRequest(valid.name(), null, valid.description(), valid.frequency(),
                valid.reminderFrequency(), dueDate, assignedDate, false));
        assertInvalid(new GoalRequest(valid.name(), valid.category(), valid.description(), valid.frequency(),
                valid.reminderFrequency(), null, assignedDate, false));
        assertInvalid(new GoalRequest(valid.name(), valid.category(), valid.description(), valid.frequency(),
                valid.reminderFrequency(), dueDate, null, false));
        assertInvalid(new GoalRequest(valid.name(), valid.category(), valid.description(), valid.frequency(),
                valid.reminderFrequency(), dueDate, assignedDate, null));
        verifyNoInteractions(repository);
    }

    private GoalRequest validRequest(boolean completed) {
        return new GoalRequest("Synthetic goal", GoalCategories.HEALTH, "Synthetic description",
                "Daily", "Weekly", dueDate, assignedDate, completed);
    }

    private void assertInvalid(GoalRequest request) {
        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class,
                () -> service.createGoal(request)).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class,
                () -> service.updateGoal(42L, request)).getStatusCode());
    }

    private void assertFields(GoalRequest request, Goal goal) {
        assertEquals(request.name(), goal.getName());
        assertEquals(request.category(), goal.getCategory());
        assertEquals(request.description(), goal.getDescription());
        assertEquals(request.frequency(), goal.getFrequency());
        assertEquals(request.reminderFrequency(), goal.getReminderFrequency());
        assertEquals(Date.from(dueDate.atStartOfDay(ZoneOffset.UTC).toInstant()), goal.getDueDate());
        assertEquals(Date.from(assignedDate.atStartOfDay(ZoneOffset.UTC).toInstant()), goal.getAssignedDate());
        assertEquals(request.completed(), goal.isCompleted());
    }
}
