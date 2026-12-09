package org.FamilyLifeNetwork.MotherCare.forms;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "forms")
@Getter
@NoArgsConstructor
@Setter
public class Form {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 512)
    private String name;

    @Column(name = "description", nullable = false, length = 512)
    private String description;

    @JdbcTypeCode(SqlTypes.JSON)   
    @Column(name = "form_content", nullable = false)
    private String formContent;

    





}

