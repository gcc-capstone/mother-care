package org.FamilyLifeNetwork.MotherCare.goal;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AccessLevel;
import java.util.List;

import java.util.UUID;
import java.util.Date;

@Entity
@Table(name = "goals", uniqueConstraints = @UniqueConstraint(columnNames = {"name", "category"}))
// @Inheritance(strategy = InheritanceType.JOINED)
@Getter
@NoArgsConstructor //(access = AccessLevel.PROTECTED)
public class Goal {
    @Id
    private UUID id;

    @Column(name = "name", nullable = false, length = 512)
    private String name;

    @Column(name = "category", nullable = false, length = 512)
    private String category;

    @Column(name = "description", nullable = false, length = 512)
    private String description;

    @Column(name = "frequency", nullable = false, length = 512)
    private String frequency;

    @Column(name = "followUp", nullable = false, length = 512)
    private Date followUp;

    @Column(name = "completed", nullable = false)
    private boolean completed;





}
