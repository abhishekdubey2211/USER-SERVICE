package com.nimap.user.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(
	    name = "end_users",
	    uniqueConstraints = {
	        @UniqueConstraint(columnNames = "username"),
	        @UniqueConstraint(columnNames = "email"),
	        @UniqueConstraint(columnNames = "contact")
	    },
	    indexes = {
	        @Index(name = "idx_enduser_username", columnList = "username"),
	        @Index(name = "idx_enduser_email", columnList = "email"),
	        @Index(name = "idx_enduser_contact", columnList = "contact"),
	        @Index(name = "idx_enduser_created_at", columnList = "createdAt")
	    }
	)
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class EndUser {

    @Id
    @Column(length = 36, nullable = false, updatable = false)
    @Size(max = 36, message = "ID must not exceed 36 characters")
    private String id;

    @NotBlank(message = "First name is required")
    @Size(max = 50, message = "First name must not exceed 50 characters")
    @Column(nullable = false, length = 50)
    private String firstName;

    @Size(max = 50, message = "Last name must not exceed 50 characters")
    @Column(length = 50)
    private String lastName;

    @Size(max = 50, message = "Middle name must not exceed 50 characters")
    @Column(length = 50)
    private String middleName;

    @NotBlank(message = "Username is required")
    @Size(max = 50, message = "Username must not exceed 50 characters")
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @NotBlank(message = "User type is required")
    @Size(max = 30, message = "User type must not exceed 30 characters")
    @Column(length = 30)
    private String userType;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @NotBlank(message = "Contact number is required")
    @Pattern(
        regexp = "^(\\+\\d{1,3}[- ]?)?\\d{10}$",
        message = "Contact must be a valid 10-digit number with optional country code"
    )
    @Size(min = 10, max = 15, message = "Contact must be between 10 and 15 characters")
    @Column(nullable = false, unique = true, length = 15)
    private String contact;
   
//    // ✅ Many histories belong to one password
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "password_id", nullable = false)
//    private Password password;
    

    @Size(max = 10, message = "Gender must not exceed 10 characters")
    @Column(length = 10)
    private String gender;

    @Size(max = 255, message = "Profile image URL must not exceed 255 characters")
    @Column(length = 255)
    private String profileImage;

    @Pattern(
        regexp = "^(\\+\\d{1,3}[- ]?)?\\d{10}$",
        message = "Alternate contact must be a valid 10-digit number with optional country code"
    )
    @Size(max = 15, message = "Alternate contact must not exceed 15 characters")
    @Column(length = 15)
    private String alternateContact;

    @Email(message = "Alternate email must be valid")
    @Size(max = 100, message = "Alternate email must not exceed 100 characters")
    @Column(length = 100)
    private String alternateEmail;

    @Size(max = 50, message = "Nationality must not exceed 50 characters")
    @Column(length = 50)
    private String nationality;

    @Size(max = 80, message = "Occupation must not exceed 80 characters")
    @Column(length = 80)
    private String occupation;

    @Size(max = 80, message = "Designation must not exceed 80 characters")
    @Column(length = 80)
    private String designation;

    @Size(max = 100, message = "Session key must not exceed 100 characters")
    @Column(length = 100)
    private String uniqueSessionKey;

    @OneToMany(mappedBy = "endUser", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Address> address;

    @OneToMany(mappedBy = "endUser", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UserParameterDetails> userParameterDetails;

    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    private LocalDateTime deletedAt;

    @Column(nullable = false)
    private byte active = 1;

    @Column( name ="isblocked",nullable = false)
    private byte isBlocked = 0;

    @Column( name ="isdelete",nullable = false)
    private byte isDelete = 0;
    
    @NotBlank(message = "Role is required")
    @Size(max = 30, message = "Role must not exceed 30 characters")
    @Column(length = 30)
    private String role="ADMIN";  // Example: ROLE_ADMIN, ROLE_USER, etc.

  @NotBlank(message = "Password is required")
//  @Pattern(
//      regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,20}$",
//      message = "Password must be 8–20 characters long, include uppercase, lowercase, digit, and special character"
//  )
//  @Size(min = 8, max = 50, message = "Password must be between 8 and 50 characters")
  @Column(nullable = false, length = 150)
  private String password;
  
    
    @PrePersist
    public void assignIdIfMissing() {
        if (this.id == null || this.id.isBlank()) {
            this.id = java.util.UUID.randomUUID().toString();
        }
        if (createdAt == null) {
            createdAt = LocalDateTime.now(); 
        }
    }

}
