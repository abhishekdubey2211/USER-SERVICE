package com.nimap.user.model;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(
    name = "parameter_details",
    indexes = {
        @Index(name = "idx_refrence_id", columnList = "refrence_id"),
        @Index(name = "idx_parameter_id", columnList = "parameter_id"),
        @Index(name = "idx_sr_no", columnList = "sr_no")
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class ParameterDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parameter_id", nullable = false)
    private ParameterDefinition parameterDefinition;

    @Column(name = "refrence_id", nullable = false)
    private Long refrenceId;       // e.g. "USERID", "ORGID", "DATATEMPLATEID"

    @Column(name = "sr_no")
    private Integer srNo;

    @Column(name = "value", length = 500)
    private String value;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by", length = 100)
    private String updatedBy;
}
