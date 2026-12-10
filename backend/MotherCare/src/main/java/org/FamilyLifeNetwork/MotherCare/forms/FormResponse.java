package org.FamilyLifeNetwork.MotherCare.forms;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.FamilyLifeNetwork.MotherCare.parent.Parent;

import java.util.Date;

@Entity
@Table(name = "form_responses")
@Getter
@NoArgsConstructor
@Setter
public class FormResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 512)
    private String name;

    @JdbcTypeCode(SqlTypes.JSON)   
    @Column(name = "form_content", nullable = false)
    private String formContent;

    @ManyToOne
    @JoinColumn(name = "form_id", nullable = false)
    private Form form;

    @ManyToOne 
    @JoinColumn(name = "parent_id", nullable = false)
    private Parent parent;

    @Column(name = "submitted_date", nullable = false)
    private Date submittedDate;
    





}

