
package com.bizpulse.membership;

import com.bizpulse.business.Business;
import com.bizpulse.user.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "business_memberships", uniqueConstraints = {
        @UniqueConstraint(name = "uk_membership_user_business", columnNames = { "user_id", "business_id" })
})
public class BusinessMembership {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "business_id", nullable = false)
    private Business business;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MembershipRole role;

    @Column(name = "joined_at", nullable = false, updatable = false)
    private LocalDateTime joinedAt;

    protected BusinessMembership() {
    }

    public BusinessMembership(User user, Business business, MembershipRole role) {
        this.user = user;
        this.business = business;
        this.role = role;
    }

    @PrePersist
    protected void onCreate() {
        joinedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Business getBusiness() {
        return business;
    }

    public MembershipRole getRole() {
        return role;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void changeRole(MembershipRole role) {
        this.role = role;
    }
}
