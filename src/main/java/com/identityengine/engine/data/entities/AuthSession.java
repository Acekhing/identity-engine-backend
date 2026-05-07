package com.identityengine.engine.data.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "auth_sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuthSession extends BaseEntity {

    @Column(nullable = false)
    private String redirectUri;

    @Column(nullable = false)
    private String state;

    @Column(nullable = false)
    private String pkceChallenge;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToOne(mappedBy = "authSession", cascade = CascadeType.ALL, orphanRemoval = true)
    private AuthChallenge authChallenge;
}
