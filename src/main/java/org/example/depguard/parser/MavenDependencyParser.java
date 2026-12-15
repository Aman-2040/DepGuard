package org.example.depguard.parser;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.example.depguard.parser.MavenPom;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;

@Component
public class MavenDependencyParser {

    private final XmlMapper xmlMapper = new XmlMapper();

    public MavenDependencyParser() {
        xmlMapper.configure(
                DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false
        );
    }

    public MavenPom parse(File pomFile) throws IOException {
        return xmlMapper.readValue(pomFile, MavenPom.class);
    }
}