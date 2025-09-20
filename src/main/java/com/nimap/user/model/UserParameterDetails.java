package com.nimap.user.model;

import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(
	    name = "user_parameter_details",
	    indexes = {
	        @Index(name = "idx_param_user_id", columnList = "user_id"),
	        @Index(name = "idx_param_parameter_id", columnList = "parameterId"),
	        @Index(name = "idx_param_srno", columnList = "srNo")
	    }
	)@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class UserParameterDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    @Min(value = 1, message = "Parameter ID must be a positive number")
    private int parameterId;

    @Column(nullable = false)
    @Min(value = 1, message = "Serial number must be a positive number")
    private int srNo;

    @NotBlank(message = "Value is required")
    @Size(max = 255, message = "Value must not exceed 255 characters")
    @Column(nullable = false, length = 255)
    private String value;

    @Size(max = 50, message = "Description must not exceed 50 characters")
    @Column(length = 50)
    private String description;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private EndUser endUser;

}
