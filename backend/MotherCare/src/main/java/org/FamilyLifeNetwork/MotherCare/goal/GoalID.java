package org.FamilyLifeNetwork.MotherCare.goal;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import jakarta.persistence.Embeddable;
import java.util.Date;

@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class GoalID implements Serializable {
    private String name;
    private Date dueDate;
    
}
