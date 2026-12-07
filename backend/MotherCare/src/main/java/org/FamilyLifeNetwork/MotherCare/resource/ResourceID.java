package org.FamilyLifeNetwork.MotherCare.resource;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import jakarta.persistence.Embeddable;
import lombok.Setter;
import java.util.List;

@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Setter
public class ResourceID implements Serializable {
    private String name;
    private category category;
    private List<counties> countiesServed;
    
}
