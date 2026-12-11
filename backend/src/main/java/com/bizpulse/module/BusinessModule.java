package com.bizpulse.module;

import java.time.LocalDateTime;

import com.bizpulse.business.Business;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "business_modules", uniqueConstraints = {
        @UniqueConstraint(name = "uk_business_module", columnNames = { "business_id", "module_id" })
})
public class BusinessModule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "business_id", nullable = false)
    private Business business;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "module_id", nullable = false)
    private Module module;

    @Column(nullable = false)
    private boolean enabled = false;

    @Column(name = "activated_at")
    private LocalDateTime activatedAt;

    protected BusinessModule() {
    }

    public BusinessModule(Business business, Module module, boolean enabled) {
        this.business = business;
        this.module = module;
        this.enabled = enabled;
        if (enabled) {
            this.activatedAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public Business getBusiness() {
        return business;
    }

    public Module getModule() {
        return module;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void updateEnabled(boolean enabled) {
        this.enabled = enabled;
        this.activatedAt = enabled ? LocalDateTime.now() : null;
    }

    public LocalDateTime getActivatedAt() {
        return activatedAt;
    }
}