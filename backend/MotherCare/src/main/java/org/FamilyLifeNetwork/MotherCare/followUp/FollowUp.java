package org.FamilyLifeNetwork.MotherCare.followUp;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.FamilyLifeNetwork.MotherCare.parent.Parent;

import java.util.UUID;
import java.util.Date;

@Entity
@Table(name = "follow_ups", uniqueConstraints = @UniqueConstraint(columnNames = {"UUID"}))
@Getter
@NoArgsConstructor
public class FollowUp {

    @Id
    private UUID id;

    @Column(name = "dueDate", nullable = false, length = 512)
    private Date name;

    @Column(name = "wouldRecommend", nullable = false)
    private boolean category;

    @Column(name = "parent", nullable = false)
    @ManyToOne 
    @JoinColumn(name = "id")
    private Parent parent;

    @Column(name = "message", nullable = false)
    private String message;

    @Column(name = "frequencyOfReminders", nullable = false)
    private String frequencyOfReminders;

}
