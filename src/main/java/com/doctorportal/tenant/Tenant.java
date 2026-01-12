package com.doctorportal.tenant;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "tenants")
public class Tenant {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, unique = true, length = 150)
    private String slug;

    @Column(unique = true, length = 255)
    private String domain;

    @Column(length = 20)
    private String status; // ACTIVE | INACTIVE

    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    // Default language for this tenant (e.g., "en")
    @Column(name = "default_language", length = 10)
    private String defaultLanguage;

    // CSV list of supported languages, e.g., "en,or,bn"
    @Column(name = "languages_csv", length = 255)
    private String languagesCsv;

    @PrePersist
    public void prePersist() {
        OffsetDateTime now = OffsetDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (status == null) {
            status = "ACTIVE";
        }
        if (id == null) {
            id = UUID.randomUUID();
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = OffsetDateTime.now();
    }

    // --- getters ---

    public UUID getId() { return id; }
    public String getStatus() { return status; }
    public boolean isActive() { return "ACTIVE".equalsIgnoreCase(status); }
    public String getName() { return name; }
    public String getDomain() { return domain; }
    public String getSlug() { return slug; }
    public String getDefaultLanguage() { return defaultLanguage; }
    public String getLanguagesCsv() { return languagesCsv; }

    // --- setters ---

    public void setName(String name) { this.name = name; }
    public void setSlug(String slug) { this.slug = slug; }
    public void setDomain(String domain) { this.domain = domain; }
    public void setStatus(String status) { this.status = status; }
    public void setDefaultLanguage(String defaultLanguage) { this.defaultLanguage = defaultLanguage; }
    public void setLanguagesCsv(String languagesCsv) { this.languagesCsv = languagesCsv; }
}