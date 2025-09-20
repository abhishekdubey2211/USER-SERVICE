package com.nimap.user.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
	    name = "addresses",
	    indexes = {
	        @Index(name = "idx_address_user_id", columnList = "user_id"),
	        @Index(name = "idx_address_city", columnList = "city"),
	        @Index(name = "idx_address_state", columnList = "state"),
	    }
	)
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Address Line 1 is required")
    @Size(max = 100, message = "Address Line 1 must not exceed 100 characters")
    @Column(nullable = false, length = 100)
    private String addressLine1;

    @Size(max = 100, message = "Address Line 2 must not exceed 100 characters")
    @Column(length = 100)
    private String addressLine2;

    @Size(max = 100, message = "Landmark must not exceed 100 characters")
    @Column(length = 100)
    private String landmark;

    @Size(max = 50, message = "Village must not exceed 50 characters")
    @Column(length = 50)
    private String village;

    @NotBlank(message = "City is required")
    @Size(max = 50, message = "City must not exceed 50 characters")
    @Column(nullable = false, length = 50)
    private String city;

    @NotBlank(message = "State is required")
    @Size(max = 50, message = "State must not exceed 50 characters")
    @Column(nullable = false, length = 50)
    private String state;

    @NotBlank(message = "Country is required")
    @Size(max = 50, message = "Country must not exceed 50 characters")
    @Column(nullable = false, length = 50)
    private String country;

    @NotBlank(message = "Postal code is required")
    @Size(max = 15, message = "Postal code must not exceed 15 characters")
    @Column(nullable = false, length = 15)
    private String postalCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @NotNull(message = "Address type is required")
    private AddressType addressType;

    @Column(nullable = false)
    private boolean isPrimary = false;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private EndUser endUser;

}
