package com.nimap.user.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
    name = "end_user_passwords",
    indexes = {
        @Index(name = "idx_password_enduser", columnList = "end_user_id"),
        @Index(name = "idx_password_last_changed", columnList = "last_changed"),
        @Index(name = "idx_password_expires_at", columnList = "expires_at")
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class Password {

    @Id
    @Column(length = 36, nullable = false, updatable = false)
    @Size(max = 36, message = "ID must not exceed 36 characters")
    private String id;

    // ✅ One-to-One with EndUser (unique)
    @OneToOne
    @JoinColumn(name = "end_user_id", nullable = false, unique = true)
    private EndUser endUser;

    @NotBlank(message = "Hashed password cannot be blank")
    @Column(name = "hashed_password", nullable = false, length = 255)
    private String hashedPassword;

    @NotBlank(message = "Salt cannot be blank")
    @Column(name = "salt", nullable = false, length = 128)
    private String salt;

    @PastOrPresent(message = "Last changed must be in the past or present")
    @Column(name = "last_changed", nullable = false)
    private LocalDateTime lastChanged;

    @Future(message = "Expiry must be in the future")
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "must_change", nullable = false)
    private Boolean mustChange = false;

    @Min(value = 0, message = "Failed attempts cannot be negative")
    @Column(name = "failed_attempts", nullable = false)
    private int failedAttempts = 0;

    @Column(name = "last_failed_attempt")
    private LocalDateTime lastFailedAttempt;

    // ✅ One-to-Many: A password can have multiple histories
    @OneToMany(mappedBy = "password", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<PasswordHistory> passwordHistory = new ArrayList<>();
    
    @CreatedDate
    @Column(name = "created_at", updatable = false, nullable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
