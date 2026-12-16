package org.example.depguard.dependency;

import org.example.depguard.parser.MavenPomDependency;
import org.example.depguard.scan.Scan;
import org.example.depguard.scan.ScanRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DependencyPersistenceService {

    private final DependencyRepository dependencyRepository;
    private final ScanRepository scanRepository;

    public DependencyPersistenceService(
            DependencyRepository dependencyRepository,
            ScanRepository scanRepository) {

        this.dependencyRepository = dependencyRepository;
        this.scanRepository = scanRepository;
    }

    public void saveDependencies(Long scanId, List<MavenPomDependency> dependencies) {
        Scan scan = scanRepository.findById(scanId)
                .orElseThrow(() -> new RuntimeException("Scan not found"));

        List<Dependency> entities = new ArrayList<>();

        for (MavenPomDependency dep : dependencies) {
            if (dep.getVersion() == null || dep.getVersion().isBlank()) {
                continue;
            }

            Dependency dependency = new Dependency(
                    dep.getGroupId() + ":" + dep.getArtifactId(),
                    dep.getVersion(),
                    "MAVEN"
            );

            scan.addDependency(dependency);
            entities.add(dependency);
        }

        dependencyRepository.saveAll(entities);
    }

}