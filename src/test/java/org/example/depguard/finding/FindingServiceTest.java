package org.example.depguard.finding;

import org.example.depguard.dependency.Dependency;
import org.example.depguard.dependency.DependencyRepository;
import org.example.depguard.dto.FindingCreateDTO;
import org.example.depguard.dto.FindingResponseDTO;
import org.example.depguard.dto.FindingSummaryDTO;
import org.example.depguard.scan.Scan;
import org.example.depguard.scan.ScanRepository;
import org.example.depguard.scan.ScanStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FindingServiceTest {

    @Mock
    private FindingRepository findingRepository;

    @Mock
    private ScanRepository scanRepository;

    @InjectMocks
    private FindingService findingService;

    @Mock
    private DependencyRepository dependencyRepository;

    @Test
    void createFinding_whenScanIsRunning_savesFinding() {
        Scan scan = mock(Scan.class);
        when(scan.getId()).thenReturn(1L);
        when(scan.getStatus()).thenReturn(ScanStatus.RUNNING);
        doAnswer(invocation -> {
            Finding finding = invocation.getArgument(0);
            finding.setScan(scan);
            return null;
        }).when(scan).addFinding(any(Finding.class));
        when(scanRepository.findById(1L)).thenReturn(Optional.of(scan));



        FindingCreateDTO request = new FindingCreateDTO(
                "Vulnerable dependency",
                "A vulnerability was found",
                Severity.HIGH,
                "jackson-databind",
                "2.9.0",
                "2.9.10",
                "CVE-2020-0000",
                100L
        );

        when(findingRepository.save(any(Finding.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Dependency dependency = new Dependency(
                "jackson-databind", "2.9.0", "MAVEN"
        );
        dependency.setScan(scan);

        when(dependencyRepository.findById(100L))
                .thenReturn(Optional.of(dependency));

        FindingResponseDTO response = findingService.createFinding(1L, request);

        assertEquals("Vulnerable dependency", response.getTitle());
        assertEquals(Severity.HIGH, response.getSeverity());
        assertEquals("jackson-databind", response.getDependencyName());
        assertEquals("2.9.0", response.getInstalledVersion());
        verify(findingRepository).save(any(Finding.class));
        verify(findingRepository).save(argThat(finding ->
                finding.getDependency() == dependency));
    }

    @Test
    void createFinding_whenScanIsNotRunning_throwsBadRequest() {
        Scan scan = new Scan(ScanStatus.COMPLETED);
        when(scanRepository.findById(1L)).thenReturn(Optional.of(scan));

        FindingCreateDTO request = new FindingCreateDTO(
                "Vulnerable dependency",
                "A vulnerability was found",
                Severity.HIGH,
                "jackson-databind",
                "2.9.0",
                "2.9.10",
                "CVE-2020-0000",
                100L
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> findingService.createFinding(1L, request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(findingRepository, never()).save(any(Finding.class));
    }

    @Test
    void createFinding_whenScanDoesNotExist_throwsNotFound() {
        when(scanRepository.findById(1L)).thenReturn(Optional.empty());

        FindingCreateDTO request = new FindingCreateDTO(
                "Vulnerable dependency",
                "A vulnerability was found",
                Severity.HIGH,
                "jackson-databind",
                "2.9.0",
                "2.9.10",
                "CVE-2020-0000",
                100L
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> findingService.createFinding(1L, request)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(findingRepository, never()).save(any(Finding.class));
    }

    @Test
    void getFindingsByScanId_whenSeverityProvided_usesSeverityFilter() {
        Scan scan = new Scan(ScanStatus.COMPLETED);
        when(scanRepository.findById(1L)).thenReturn(Optional.of(scan));

        Pageable pageable = Pageable.unpaged();
        Page<Finding> emptyPage = new PageImpl<>(List.of());

        when(findingRepository.findByScanIdAndSeverity(
                1L, Severity.HIGH, pageable
        )).thenReturn(emptyPage);

        Page<FindingResponseDTO> response =
                findingService.getFindingsByScanId(1L, Severity.HIGH, pageable);

        assertTrue(response.isEmpty());

        verify(findingRepository).findByScanIdAndSeverity(
                1L, Severity.HIGH, pageable
        );
        verify(findingRepository, never()).findByScanId(1L, pageable);
    }

    @Test
    void getFindingsByScanId_whenSeverityIsNull_usesUnfilteredQuery() {
        Scan scan = new Scan(ScanStatus.COMPLETED);
        when(scanRepository.findById(1L)).thenReturn(Optional.of(scan));

        Pageable pageable = Pageable.unpaged();
        Page<Finding> emptyPage = new PageImpl<>(List.of());

        when(findingRepository.findByScanId(1L, pageable))
                .thenReturn(emptyPage);

        Page<FindingResponseDTO> response =
                findingService.getFindingsByScanId(1L, null, pageable);

        assertTrue(response.isEmpty());

        verify(findingRepository).findByScanId(1L, pageable);
        verify(findingRepository, never())
                .findByScanIdAndSeverity(anyLong(), any(Severity.class), any(Pageable.class));
    }

    @Test
    void getFindingById_whenFindingExists_returnsFinding() {
        Scan scan = mock(Scan.class);
        when(scan.getId()).thenReturn(1L);
        when(scanRepository.findById(1L))
                .thenReturn(Optional.of(scan));

        Finding finding = new Finding(
                "Vulnerable dependency",
                "A vulnerability was found",
                Severity.HIGH,
                "jackson-databind",
                "2.9.0",
                "2.9.10",
                "CVE-2020-0000"
        );
        finding.setScan(scan);

        when(findingRepository.findByScanIdAndId(1L, 10L))
                .thenReturn(Optional.of(finding));

        FindingResponseDTO response =
                findingService.getFindingById(1L, 10L);

        assertEquals("Vulnerable dependency", response.getTitle());
        assertEquals(Severity.HIGH, response.getSeverity());
        assertEquals("jackson-databind", response.getDependencyName());
        assertEquals(1L, response.getScanId());
    }

    @Test
    void getFindingById_whenFindingDoesNotExist_throwsNotFound() {
        Scan scan = new Scan(ScanStatus.COMPLETED);
        when(scanRepository.findById(1L)).thenReturn(Optional.of(scan));
        when(findingRepository.findByScanIdAndId(1L, 10L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> findingService.getFindingById(1L, 10L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void getFindingSummary_returnsCountsBySeverity() {
        Scan scan = new Scan(ScanStatus.COMPLETED);
        when(scanRepository.findById(1L)).thenReturn(Optional.of(scan));

        List<Object[]> counts = List.of(
                new Object[]{Severity.CRITICAL, 2L},
                new Object[]{Severity.HIGH, 3L},
                new Object[]{Severity.MEDIUM, 4L},
                new Object[]{Severity.LOW, 1L}
        );

        when(findingRepository.countFindingsBySeverity(1L))
                .thenReturn(counts);

        FindingSummaryDTO response = findingService.getFindingSummary(1L);

        assertEquals(2L, response.getCritical());
        assertEquals(3L, response.getHigh());
        assertEquals(4L, response.getMedium());
        assertEquals(1L, response.getLow());
        assertEquals(10L, response.getTotal());
    }

    @Test
    void getFindingSummary_whenNoFindings_returnsZeroCounts() {
        Scan scan = new Scan(ScanStatus.COMPLETED);
        when(scanRepository.findById(1L)).thenReturn(Optional.of(scan));
        when(findingRepository.countFindingsBySeverity(1L))
                .thenReturn(List.of());

        FindingSummaryDTO response = findingService.getFindingSummary(1L);

        assertEquals(0L, response.getCritical());
        assertEquals(0L, response.getHigh());
        assertEquals(0L, response.getMedium());
        assertEquals(0L, response.getLow());
        assertEquals(0L, response.getTotal());
    }


}
