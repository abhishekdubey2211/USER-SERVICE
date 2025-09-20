package com.nimap.user.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "end_user_password_history",
    indexes = {
        @Index(name = "idx_history_password", columnList = "password_id"),
        @Index(name = "idx_history_changed_on", columnList = "changed_on")
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PasswordHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(length = 36, nullable = false, updatable = false)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "password_id", nullable = false)
    private Password password;

    @NotBlank(message = "Hashed password cannot be blank")
    @Column(name = "hashed_password", nullable = false, length = 255)
    private String hashedPassword;

    @PastOrPresent(message = "ChangedOn must be past or present")
    @Column(name = "changed_on", nullable = false)
    private LocalDateTime changedOn;
}
