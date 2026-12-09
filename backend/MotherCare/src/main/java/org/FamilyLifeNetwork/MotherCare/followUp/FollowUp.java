package org.FamilyLifeNetwork.MotherCare.followUp;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import org.FamilyLifeNetwork.MotherCare.parent.Parent;

import java.util.Date;

@Entity
@Table(name = "follow_ups")
@Getter
@Setter 
@NoArgsConstructor
public class FollowUp {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "dueDate", nullable = false, length = 512)
    private Date dueDate;

    @Column(name = "wouldRecommend", nullable = false)
    private boolean wouldRecommend;

    @ManyToOne 
    @JoinColumn(name = "parent_id")
    private Parent parent;

    @Column(name = "message", nullable = false)
    private String message;

    @Column(name = "frequencyOfReminders", nullable = false)
    private String frequencyOfReminders;

    @Column(name = "assigned_date", nullable = false)
    private Date assignedDate;

    @Column(name = "feedback", nullable = true)
    private String feedback;

}
