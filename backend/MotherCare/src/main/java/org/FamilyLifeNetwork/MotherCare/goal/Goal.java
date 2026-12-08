package org.FamilyLifeNetwork.MotherCare.goal;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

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

    





}
