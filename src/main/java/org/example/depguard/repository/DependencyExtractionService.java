
package org.example.depguard.repository;

import org.example.depguard.parser.MavenDependencyParser;
import org.example.depguard.parser.MavenPom;
import org.example.depguard.parser.MavenPomDependency;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@Service
public class DependencyExtractionService {

    private final RepositoryService repositoryService;
    private final MavenDependencyParser mavenDependencyParser;

    public DependencyExtractionService(
            RepositoryService repositoryService,
            MavenDependencyParser mavenDependencyParser) {
        this.repositoryService = repositoryService;
        this.mavenDependencyParser = mavenDependencyParser;
    }

    public List<Path> findPomFiles(Path repoPath) throws IOException {

        try (Stream<Path> paths = Files.walk(repoPath)) {

            return paths
                    .filter(path -> path.getFileName()
                            .toString().equals("pom.xml"))
                    .toList();
        }
    }

    public List<MavenPomDependency> extractDependencies(String repoUrl)
            throws IOException, InterruptedException {

        Path repoPath = repositoryService.cloneRepository(repoUrl);

        List<Path> pomFiles = findPomFiles(repoPath);

        List<MavenPomDependency> dependencies = new ArrayList<>();

        for (Path pomFile : pomFiles) {

            MavenPom pom = mavenDependencyParser.parse(pomFile.toFile());

            if (pom.getDependencies() != null) {
                dependencies.addAll(pom.getDependencies());
            }
        }

        return dependencies;
    }
}
