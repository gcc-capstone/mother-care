package org.FamilyLifeNetwork.MotherCare.goal;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
class GoalAssignmentService {
    private final GoalRepository goals;

    GoalAssignmentService(GoalRepository goals) {
        this.goals = goals;
    }

    List<GoalResponse> findForParent(UUID parentId) {
        return goals.findAllByParent_IdOrderByDueDateAscIdAsc(parentId).stream()
                .map(GoalResponse::from).toList();
    }
}
