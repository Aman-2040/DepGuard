
package org.example.depguard.repository;

import org.example.depguard.parser.MavenDependencyParser;
import org.example.depguard.parser.MavenPomDependency;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DependencyExtractionServiceTest {

    @Test
    void findPomFiles_findsNestedPomFiles() throws Exception {

        Path repo = Files.createTempDirectory("test-repo-");

        Files.createFile(repo.resolve("pom.xml"));

        Path backend = Files.createDirectories(
                repo.resolve("backend")
        );

        Files.createFile(backend.resolve("pom.xml"));

        DependencyExtractionService service =
                new DependencyExtractionService(
                        new RepositoryService(),
                        new MavenDependencyParser()
                );

        List<Path> result = service.findPomFiles(repo);

        assertEquals(2, result.size());
    }


    @Test
    void extractDependencies_fromGitHubRepository() throws Exception {

        RepositoryService repositoryService = new RepositoryService();
        MavenDependencyParser parser = new MavenDependencyParser();

        DependencyExtractionService service =
                new DependencyExtractionService(repositoryService, parser);

        List<MavenPomDependency> dependencies =
                service.extractDependencies(
                        "https://github.com/spring-projects/spring-petclinic.git"
                );

        assertFalse(dependencies.isEmpty());

        assertTrue(dependencies.stream()
                .anyMatch(d -> "spring-boot-starter-webmvc".equals(d.getArtifactId())));
    }

}
