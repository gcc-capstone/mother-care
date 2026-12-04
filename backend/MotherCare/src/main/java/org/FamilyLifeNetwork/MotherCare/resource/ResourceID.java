package org.FamilyLifeNetwork.MotherCare.resource;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import jakarta.persistence.Embeddable;


@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class ResourceID implements Serializable {
    private String name;
    private String category;
    private String countiesServed;
    
}
