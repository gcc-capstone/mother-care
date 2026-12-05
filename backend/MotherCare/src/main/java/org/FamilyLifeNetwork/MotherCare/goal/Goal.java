package org.FamilyLifeNetwork.MotherCare.goal;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Table(name = "goals", uniqueConstraints = @UniqueConstraint(columnNames = {"goalID"}))
@Getter
@NoArgsConstructor
public class Goal {

    @EmbeddedId
    private GoalID goalID;

    // @Column(name = "name", nullable = false, length = 512)
    // private String name;

    @Column(name = "category", nullable = false, length = 512)
    private String category;

    @Column(name = "description", nullable = false, length = 512)
    private String description;

    @Column(name = "frequency", nullable = false, length = 512)
    private String frequency;

    // @Column(name = "dueDate", nullable = false, length = 512)
    // private Date dueDate;

    @Column(name = "assignedDate", nullable = false)
    private Date assignedDate;

    @Column(name = "completed", nullable = false)
    private boolean completed;

    





}
