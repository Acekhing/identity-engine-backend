package com.identityengine.engine.data.entities;

import com.identityengine.engine.data.enums.PortalUserRole;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "portal_users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PortalUser extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PortalUserRole role = PortalUserRole.DEVELOPER;

    @Column(name = "user_support_key", nullable = false, unique = true, length = 20)
    private String userSupportKey;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "preferred_sms_offering_id")
    private SmsProviderOffering preferredSmsOffering;
}
