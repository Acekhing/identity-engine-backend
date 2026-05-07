package com.identityengine.engine.data.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "auth_challenges")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuthChallenge extends BaseEntity {

    @Column(nullable = false)
    private String phone;

    @Column(nullable = false)
    private String channel;

    @Column(nullable = false)
    private String otpHash;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    @Column(nullable = false)
    private int attempts;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private AuthSession authSession;
}
