package org.example.depguard.dependency;

import jakarta.persistence.*;
import org.example.depguard.finding.Finding;
import org.example.depguard.scan.Scan;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "dependencies")
public class Dependency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String version;

    @Column(nullable = false)
    private String ecosystem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "scan_id", nullable = false)
    private Scan scan;

    @OneToMany(mappedBy = "dependency")
    private List<Finding> findings = new ArrayList<>();

    public Dependency() {
    }

    public Dependency(String name, String version, String ecosystem) {
        this.name = name;
        this.version = version;
        this.ecosystem = ecosystem;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getVersion() {
        return version;
    }

    public String getEcosystem() {
        return ecosystem;
    }

    public Scan getScan() {
        return scan;
    }

    public void setScan(Scan scan) {
        this.scan = scan;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public void setEcosystem(String ecosystem) {
        this.ecosystem = ecosystem;
    }

    public List<Finding> getFindings() {
        return findings;
    }

    public void setFindings(List<Finding> findings) {
        this.findings = findings;
    }

    public void addFinding(Finding finding) {
        findings.add(finding);
        finding.setDependency(this);
    }
}