package com.nimap.user.model;

import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(
    name = "parameter_definition", // corrected spelling
    indexes = {
        @Index(name = "idx_parameter_info_id", columnList = "parameter_info_id"),
        @Index(name = "idx_parameter_id", columnList = "parameter_id")
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class ParameterDefinition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "parameter_id")
    private Long parameterId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parameter_info_id", nullable = false)
    private ParameterInfo parameterInfo;

    @Column(name = "parameter_name", nullable = false, length = 150)
    private String parameterName;
    
    @Column(name = "description", length = 500)
    private String description;
}