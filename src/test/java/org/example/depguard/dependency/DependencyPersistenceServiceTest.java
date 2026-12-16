package org.example.depguard.dependency;

import org.example.depguard.dependency.DependencyPersistenceService;
import org.example.depguard.dependency.DependencyRepository;
import org.example.depguard.parser.MavenPomDependency;
import org.example.depguard.scan.Scan;
import org.example.depguard.scan.ScanRepository;
import org.example.depguard.scan.ScanStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DependencyPersistenceServiceTest {

    @Mock
    private DependencyRepository dependencyRepository;

    @Mock
    private ScanRepository scanRepository;

    @InjectMocks
    private DependencyPersistenceService persistenceService;

    @Test
    void saveDependencies_shouldSaveValidDependencies() {
        Scan scan = new Scan(ScanStatus.PENDING);

        when(scanRepository.findById(1L)).thenReturn(Optional.of(scan));

        MavenPomDependency dep = new MavenPomDependency();
        dep.setGroupId("org.springframework.boot");
        dep.setArtifactId("spring-boot-starter-web");
        dep.setVersion("3.4.0");

        persistenceService.saveDependencies(1L, List.of(dep));

        ArgumentCaptor<Iterable<Dependency>> captor =
                ArgumentCaptor.forClass(Iterable.class);

        verify(dependencyRepository).saveAll(captor.capture());

        Dependency saved = captor.getValue().iterator().next();

        assertEquals("org.springframework.boot:spring-boot-starter-web", saved.getName());
        assertEquals("3.4.0", saved.getVersion());
        assertEquals("MAVEN", saved.getEcosystem());
        assertSame(scan, saved.getScan());
    }

    @Test
    void saveDependencies_shouldSkipDependenciesWithoutVersion() {
        Scan scan = new Scan(ScanStatus.PENDING);

        when(scanRepository.findById(1L)).thenReturn(Optional.of(scan));

        MavenPomDependency dep = new MavenPomDependency();
        dep.setGroupId("org.springframework.boot");
        dep.setArtifactId("spring-boot-starter-web");

        persistenceService.saveDependencies(1L, List.of(dep));

        verify(dependencyRepository).saveAll(
                argThat((Iterable<Dependency> list) -> !list.iterator().hasNext())
        );
    }

    @Test
    void saveDependencies_shouldThrowExceptionWhenScanNotFound() {
        when(scanRepository.findById(500L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> persistenceService.saveDependencies(500L, List.of()));

        verify(dependencyRepository, never()).saveAll(anyList());
    }
}