package org.FamilyLifeNetwork.MotherCare.forms;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.FamilyLifeNetwork.MotherCare.parent.Parent;

@Entity
@Table(name = "form_responses")
@Getter
@NoArgsConstructor
@Setter
public class FormResponses {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 512)
    private String name;

    @JdbcTypeCode(SqlTypes.JSON)   
    @Column(name = "form_content", nullable = false)
    private String formContent;

    @ManyToOne 
    @JoinColumn(name = "parent_id")
    private Parent parent;

    





}

