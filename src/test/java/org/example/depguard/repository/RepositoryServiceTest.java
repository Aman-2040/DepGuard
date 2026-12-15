package org.example.depguard.repository;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class RepositoryServiceTest {

    @Test
    void cloneRepository_success() throws Exception {
        RepositoryService service = new RepositoryService();

        Path repoPath = service.cloneRepository(
                "https://github.com/spring-projects/spring-petclinic.git"
        );

        assertTrue(Files.exists(repoPath));
        assertTrue(Files.exists(repoPath.resolve("pom.xml")));
    }
}