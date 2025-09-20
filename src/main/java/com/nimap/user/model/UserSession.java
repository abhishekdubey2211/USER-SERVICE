package com.nimap.user.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "end_user_sessions",
        indexes = {
                @Index(name = "idx_session_id", columnList = "sessionId", unique = true),
                @Index(name = "idx_session_ip", columnList = "ip"),
                @Index(name = "idx_session_active", columnList = "active"),
                @Index(name = "idx_session_expires_at", columnList = "expiresAt"),
                @Index(name = "idx_session_country", columnList = "country"),
                @Index(name = "idx_session_city", columnList = "city")
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class UserSession {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(length = 36, nullable = false, updatable = false)
    private String id;

    @NotBlank(message = "Session ID cannot be blank")
    @Size(max = 100, message = "Session ID must not exceed 100 characters")
    @Column(nullable = false, unique = true, length = 100)
    private String sessionId;

    @NotBlank(message = "IP address cannot be blank")
    @Size(max = 50, message = "IP must not exceed 50 characters")
    @Column(nullable = false, length = 50)
    private String ip;

    @NotBlank(message = "MAC address cannot be blank")
    @Size(max = 50, message = "MAC must not exceed 50 characters")
    @Column(nullable = false, length = 50)
    private String macAddress;

    @NotBlank(message = "Device information cannot be blank")
    @Size(max = 255, message = "Device info must not exceed 255 characters")
    @Column(nullable = false, length = 255)
    private String device;

    // ---------------- Geolocation ----------------
    
    @Size(max = 100)
    @Column(length = 100)
    private String country;

    @Size(max = 100)
    @Column(length = 100)
    private String state;

    @Size(max = 100)
    @Column(length = 100)
    private String city;

    @Size(max = 255)
    @Column(length = 255)
    private String location; // e.g. "Bangalore, MG Road"

    @Column(precision = 10, scale = 7)
    private Double latitude;

    @Column(precision = 10, scale = 7)
    private Double longitude;

    // ---------------- Network Details ----------------
    @Size(max = 100)
    @Column(length = 100)
    private String isp; // Internet Service Provider

    private Boolean isPrivateIp; // Internet Service Provider
    
    @Size(max = 100)
    @Column(length = 100)
    private String networkType; // WiFi, 4G, 5G, Ethernet

    @Size(max = 50)
    @Column(length = 50)
    private String browser;

    @Size(max = 50)
    @Column(length = 50)
    private String operatingSystem;

    @Size(max = 255)
    @Column(length = 255)
    private String userAgent;

    @Size(max = 50)
    @Column(length = 50)
    private String bandwidth;

    // ---------------- Audit ----------------
    @NotNull(message = "CreatedAt cannot be null")
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column
    private LocalDateTime updatedAt;

    @Column
    private LocalDateTime loggedOutAt;  // Nullable, set only when session is closed

    @NotNull(message = "ExpiresAt cannot be null")
    @Column(nullable = false)
    private LocalDateTime expiresAt;

    @NotNull(message = "Active status cannot be null")
    @Column(nullable = false)
    private Boolean active = true;

    // link with user
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "end_user_id", nullable = false)
    private EndUser endUser;
}
