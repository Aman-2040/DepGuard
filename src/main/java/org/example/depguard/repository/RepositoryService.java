
package org.example.depguard.repository;

import org.springframework.stereotype.Service;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class RepositoryService {

    public Path cloneRepository(String repoUrl)
            throws IOException, InterruptedException {

        Path tempDir = Files.createTempDirectory("depguard-");
        Path repoPath = tempDir.resolve("repo");

        ProcessBuilder builder = new ProcessBuilder(
                "git", "clone", "--depth", "1",
                repoUrl, repoPath.toString()
        );

        builder.redirectErrorStream(true);
        Process process = builder.start();

        String output = new String(
                process.getInputStream().readAllBytes()
        );

        int exitCode = process.waitFor();

        if (exitCode != 0) {
            throw new IOException("Git clone failed: " + output);
        }

        return repoPath;
    }
}
