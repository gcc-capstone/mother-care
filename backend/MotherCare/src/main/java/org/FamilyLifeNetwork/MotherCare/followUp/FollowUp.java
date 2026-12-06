package org.FamilyLifeNetwork.MotherCare.followUp;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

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

    //TODO: Change the parent field to a foreign key relationship with the Parent entity instead of a String. 
    @Column(name = "parent", nullable = false)
    private String parent;

    @Column(name = "message", nullable = false)
    private String message;

    @Column(name = "frequencyOfReminders", nullable = false)
    private String frequencyOfReminders;

}
