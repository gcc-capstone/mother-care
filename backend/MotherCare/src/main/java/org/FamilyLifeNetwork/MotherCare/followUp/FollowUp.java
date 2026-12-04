package org.FamilyLifeNetwork.MotherCare.followUp;


import org.FamilyLifeNetwork.MotherCare.parent.Parent;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AccessLevel;
import java.util.List;

import java.util.UUID;
import java.util.Date;

@Entity
@Table(name = "follow_ups", uniqueConstraints = @UniqueConstraint(columnNames = {"name", "category"}))
// @Inheritance(strategy = InheritanceType.JOINED)
@Getter
@NoArgsConstructor //(access = AccessLevel.PROTECTED)
public class FollowUp {

    @Id
    private UUID id;

    @Column(name = "dueDate", nullable = false, length = 512)
    private Date name;

    @Column(name = "wouldRecommend", nullable = false)
    private boolean category;

    @Column(name = "parent", nullable = false)
    private Parent parent;

    @Column(name = "message", nullable = false)
    private String message;

    @Column(name = "frequencyOfReminders", nullable = false)
    private String frequencyOfReminders;

}
