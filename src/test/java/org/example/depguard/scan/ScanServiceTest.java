package org.example.depguard.scan;

import org.example.depguard.dto.ScanResponseDTO;
import org.example.depguard.dto.ScanStatusUpdateDTO;
import org.example.depguard.project.Project;
import org.example.depguard.project.ProjectRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScanServiceTest {

    @Mock
    private ScanRepository scanRepository;

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private ScanService scanService;

    @Test
    void createScan_whenProjectExists_createsPendingScan() {
        Project project = new Project("Test", "https://github.com/example/test");

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(project));

        when(scanRepository.save(any(Scan.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ScanResponseDTO response = scanService.createScan(1L);

        ArgumentCaptor<Scan> captor = ArgumentCaptor.forClass(Scan.class);
        verify(scanRepository).save(captor.capture());

        Scan savedScan = captor.getValue();

        assertEquals(ScanStatus.PENDING, savedScan.getStatus());
        assertSame(project, savedScan.getProject());
        assertEquals("PENDING", response.getStatus());
    }

    @Test
    void createScanProjectNotFound() {
        when(projectRepository.findById(500L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> scanService.createScan(500L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(scanRepository, never()).save(any(Scan.class));
    }

    @Test
    void updateScanStatus_pendingToRunning_setsStartedAt() {
        Project project = mock(Project.class);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(project.getId()).thenReturn(1L);
        when(project.isDeleted()).thenReturn(false);

        Scan scan = new Scan(ScanStatus.PENDING);
        scan.setProject(project);
        when(scanRepository.findById(10L)).thenReturn(Optional.of(scan));

        ScanStatusUpdateDTO request = new ScanStatusUpdateDTO();
        request.setStatus(ScanStatus.RUNNING);

        ScanResponseDTO response =
                scanService.updateScanStatus(1L, 10L, request);

        assertEquals(ScanStatus.RUNNING, scan.getStatus());
        assertNotNull(scan.getStartedAt());
        assertEquals("RUNNING", response.getStatus());
        assertNull(scan.getCompletedAt());
    }

    @Test
    void updateScanStatus_pendingToCompleted_throwsBadRequest() {
        Project project = mock(Project.class);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(project.getId()).thenReturn(1L);
        when(project.isDeleted()).thenReturn(false);

        Scan scan = new Scan(ScanStatus.PENDING);
        scan.setProject(project);
        when(scanRepository.findById(10L)).thenReturn(Optional.of(scan));

        ScanStatusUpdateDTO request = new ScanStatusUpdateDTO();
        request.setStatus(ScanStatus.COMPLETED);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> scanService.updateScanStatus(1L, 10L, request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals(ScanStatus.PENDING, scan.getStatus());
        assertNull(scan.getStartedAt());
        assertNull(scan.getCompletedAt());
    }

    @Test
    void updateScanStatus_runningToCompleted_setsCompletedAt() {
        Project project = mock(Project.class);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(project.getId()).thenReturn(1L);
        when(project.isDeleted()).thenReturn(false);

        Scan scan = new Scan(ScanStatus.RUNNING);
        scan.setProject(project);
        when(scanRepository.findById(10L)).thenReturn(Optional.of(scan));

        ScanStatusUpdateDTO request = new ScanStatusUpdateDTO();
        request.setStatus(ScanStatus.COMPLETED);

        ScanResponseDTO response =
                scanService.updateScanStatus(1L, 10L, request);

        assertEquals(ScanStatus.COMPLETED, scan.getStatus());
        assertNotNull(scan.getCompletedAt());
        assertEquals("COMPLETED", response.getStatus());
    }

    @Test
    void getScanById_scanNotFound_throwsNotFound() {
        Project project = mock(Project.class);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(scanRepository.findById(10L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> scanService.getScanById(1L, 10L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }



}
