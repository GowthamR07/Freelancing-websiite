package com.freelancer.platform.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Account client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "freelancer_id", nullable = false)
    private FreelancerProfile freelancer;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private ProjectStatus status;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal budget;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    /** Optimistic lock: two simultaneous status changes cannot both succeed. */
    @Version
    @Column(nullable = false)
    private long version;

    /** Required by JPA. */
    protected Project() {
    }

    public Project(String title, String description, Account client, FreelancerProfile freelancer, BigDecimal budget) {
        this.title = title;
        this.description = description;
        this.client = client;
        this.freelancer = freelancer;
        this.budget = budget;
        this.status = ProjectStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    /** Call only after {@link ProjectStatus#canMoveTo} has approved the change. */
    public void moveTo(ProjectStatus next) {
        this.status = next;
        if (next == ProjectStatus.IN_PROGRESS) {
            this.startedAt = LocalDateTime.now();
        } else if (next == ProjectStatus.COMPLETED) {
            this.completedAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Account getClient() {
        return client;
    }

    public FreelancerProfile getFreelancer() {
        return freelancer;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public BigDecimal getBudget() {
        return budget;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
}
