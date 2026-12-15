package org.FamilyLifeNetwork.MotherCare.goal;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.FamilyLifeNetwork.MotherCare.parent.Parent;
import org.FamilyLifeNetwork.MotherCare.user.User;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name = "goals")
@Getter
@NoArgsConstructor
@Setter
public class Goal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 512)
    private String name;

    @Column(name = "category", nullable = false, length = 512)
    private GoalCategories category;

    @Column(name = "description", nullable = false, length = 512)
    private String description;

    @Column(name = "frequency", nullable = false, length = 512)
    private String frequency;

    @Column(name = "reminder_frequency", nullable = false, length = 512)
    private String reminderFrequency;

    @Column(name = "dueDate", nullable = false, length = 512)
    private Date dueDate;

    @Column(name = "assigned_date", nullable = false)
    private Date assignedDate;

    @Column(name = "completed", nullable = false)
    private boolean completed;

    // nullable for now since new addition since initial data was added
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_template_id")
    private GoalTemplate sourceTemplate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Parent parent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_by_user_id")
    private User assignedBy;

    static Goal fromTemplate(GoalTemplate template, Parent parent, User staff, LocalDate dueDate, Instant assignedAt) {
        var goal = new Goal();
        goal.sourceTemplate = Objects.requireNonNull(template);
        goal.parent = Objects.requireNonNull(parent);
        goal.assignedBy = Objects.requireNonNull(staff);
        goal.name = template.getName();
        goal.description = template.getDescription();
        goal.category = template.getCategory();
        goal.frequency = template.getFrequency();
        goal.reminderFrequency = template.getReminderFrequency();
        goal.dueDate = Date.from(dueDate.atStartOfDay(ZoneOffset.UTC).toInstant());
        goal.assignedDate = Date.from(assignedAt);
        goal.completed = false;
        return goal;
    }
}
