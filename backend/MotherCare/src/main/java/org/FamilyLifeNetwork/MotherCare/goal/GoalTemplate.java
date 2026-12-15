package org.FamilyLifeNetwork.MotherCare.goal;

import jakarta.persistence.*;
import lombok.Getter;

@Entity
@Table(name = "goal_templates")
@Getter
public class GoalTemplate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 512)
    private String name;

    @Column(name = "description", nullable = false, length = 512)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 512)
    private GoalCategories category;

    @Column(name = "frequency", nullable = false, length = 512)
    private String frequency;

    @Column(name = "reminder_frequency", nullable = false, length = 512)
    private String reminderFrequency;

    protected GoalTemplate() {
    }

    public GoalTemplate(String name, String description, GoalCategories category,
                        String frequency, String reminderFrequency) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.frequency = frequency;
        this.reminderFrequency = reminderFrequency;
    }
}
