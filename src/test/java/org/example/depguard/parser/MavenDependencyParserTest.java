package org.example.depguard.parser;

import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

class MavenDependencyParserTest {

    @Test
    void parsePom_extractsDependencies() throws Exception {

        MavenDependencyParser parser = new MavenDependencyParser();

        File file = new File("src/test/resources/sample-pom.xml");

        MavenPom pom = parser.parse(file);

        assertEquals("com.example", pom.getGroupId());
        assertEquals("my-project", pom.getArtifactId());
        assertEquals(2, pom.getDependencies().size());

        assertEquals("jackson-databind",
                pom.getDependencies().get(0).getArtifactId());

        assertEquals("spring-boot-starter-web",
                pom.getDependencies().get(1).getArtifactId());
    }
}