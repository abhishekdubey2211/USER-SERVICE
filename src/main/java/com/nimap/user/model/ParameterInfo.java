package com.nimap.user.model;

import java.time.LocalDateTime;

import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(
	    name = "parameter_master",
	    indexes = {
	        @Index(name = "idx_parameter_type_id", columnList = "parameter_type_id")
	    }
	)
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class ParameterInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "parameter_type_id")
    private Long parameterTypeId;  // Primary Key

    @Column(name = "reference_type", nullable = false, length = 100)
    private String referenceType;  // e.g. "USER", "ORG", "DATATEMPLATE"
}