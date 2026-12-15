package org.FamilyLifeNetwork.MotherCare.goal;

import org.FamilyLifeNetwork.MotherCare.parent.ParentRepository;
import org.springframework.data.domain.Sort;
import org.FamilyLifeNetwork.MotherCare.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.List;
import java.util.UUID;

@Service
class GoalAssignmentService {
    private final GoalRepository goals;

    private final ParentRepository parents;
    private final GoalTemplateRepository templates;

    GoalAssignmentService(GoalRepository goals, ParentRepository parents, GoalTemplateRepository templates) {
        this.goals = goals;
        this.parents = parents;
        this.templates = templates;
    }

    List<GoalResponse> findForParent(UUID parentId) {
        return goals.findAllByParent_IdOrderByDueDateAscIdAsc(parentId).stream()
                .map(GoalResponse::from).toList();
    }

    @Transactional
    Optional<GoalResponse> assign(UUID parentId, Long templateId, LocalDate dueDate, User staff) {
        var parent = parents.findById(parentId);
        var template = templates.findById(templateId);
        if (parent.isEmpty() || template.isEmpty()) {
            return Optional.empty();
        }
        var goal = Goal.fromTemplate(template.get(), parent.get(), staff, dueDate, Instant.now());
        return Optional.of(GoalResponse.from(goals.save(goal)));
    }

    AssignmentOptions options() {
        var order = Sort.by("name", "id");
        var parentOptions = parents.findAll(order).stream()
                .map(parent -> new ParentOption(parent.getId(), parent.getName())).toList();
        var templateOptions = templates.findAll(order).stream()
                .map(template -> new TemplateOption(template.getId(), template.getName())).toList();
        return new AssignmentOptions(parentOptions, templateOptions);
    }
    //automatically gives constructors and accessors
    record AssignmentOptions(List<ParentOption> parents, List<TemplateOption> templates) {}
    record ParentOption(UUID id, String name) {}
    record TemplateOption(Long id, String name) {}
}
