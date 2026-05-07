package com.identityengine.engine.data.entities;

import com.identityengine.engine.data.enums.ApiKeyStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "api_keys")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApiKey extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "portal_user_id", nullable = false)
    private PortalUser portalUser;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false)
    private String purpose;

    @Column(name = "key_value", nullable = false, unique = true, length = 64)
    private String keyValue;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApiKeyStatus status = ApiKeyStatus.Active;

    @Column(name = "last_used_at")
    private LocalDateTime lastUsedAt;

    @Column(name = "revoked_at")
    private LocalDateTime revokedAt;

    @OneToOne(mappedBy = "apiKey", fetch = FetchType.LAZY)
    private Client client;
}
