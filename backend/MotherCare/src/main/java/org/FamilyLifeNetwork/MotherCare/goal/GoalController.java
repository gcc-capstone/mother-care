package org.FamilyLifeNetwork.MotherCare.goal;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/mother-care/api/v1/goals")
public class GoalController {
    private final GoalService goalService;

    public GoalController(GoalService goalService) {
        this.goalService = goalService;
    }

    @GetMapping
    public List<Goal> getGoals() {
        return goalService.getGoals();
    }

    @GetMapping("/{id}")
    public Goal getGoalById(@PathVariable("id") Long id) {
        return goalService.getGoalById(id);
    }

    @PostMapping
    public ResponseEntity<Goal> createGoal(@RequestBody GoalRequest request) {
        Goal goal = goalService.createGoal(request);
        var location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(goal.getId()).toUri();
        return ResponseEntity.created(location).body(goal);
    }

    @PutMapping("/{id}")
    public Goal updateGoal(@PathVariable("id") Long id, @RequestBody GoalRequest request) {
        return goalService.updateGoal(id, request);
    }
}
