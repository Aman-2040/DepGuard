package org.example.depguard.scan;

import jakarta.persistence.*;
import org.example.depguard.dependency.Dependency;
import org.example.depguard.finding.Finding;
import org.example.depguard.project.Project;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "scans")
public class Scan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ScanStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime startedAt;

    private LocalDateTime completedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @OneToMany(mappedBy = "scan", fetch = FetchType.LAZY)
    private List<Finding> findings = new ArrayList<>();

    @OneToMany(mappedBy = "scan")
    private List<Dependency> dependencies = new ArrayList<>();

    public Scan() {}

    public Scan(ScanStatus status) {
        this.status = status;
    }

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Long getId() {
        return id;
    }

    public ScanStatus getStatus() {
        return status;
    }

    public void setStatus(ScanStatus status) {
        this.status = status;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public Project getProject() {
        return project;
    }

    public void setProject(Project project) {
        this.project = project;
    }

    public List<Finding> getFindings() {
        return findings;
    }

    public void addFinding(Finding finding) {
        findings.add(finding);
        finding.setScan(this);
    }

    public void addDependency(Dependency dependency) {
        dependencies.add(dependency);
        dependency.setScan(this);
    }

}
