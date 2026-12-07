package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import tn.esprit.backend.dto.ProjetDetailleRequest;
import tn.esprit.backend.dto.ProjetDetailleResponse;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IProjetDetailleService;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProjetDetailleControllerTests {

    private final IProjetDetailleService service = mock(IProjetDetailleService.class);
    private final ProjetDetailleController controller = new ProjetDetailleController(service);

    @Test
    void addAndUpdateMapEveryRequestFieldAndResponseField() {
        LocalDate startDate = LocalDate.of(2026, 5, 12);
        when(service.addProjetDetaille(any(ProjetDetaille.class))).thenAnswer(invocation -> {
            ProjetDetaille request = invocation.getArgument(0);
            return ProjetDetaille.builder()
                    .id(1L)
                    .description(request.getDescription())
                    .technologie(request.getTechnologie())
                    .coutProvisoire(request.getCoutProvisoire())
                    .dateDebut(request.getDateDebut())
                    .build();
        });
        when(service.updateProjetDetaille(any(ProjetDetaille.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProjetDetailleResponse added = controller.addProjetDetaille(
                new ProjetDetailleRequest(null, "Build pipeline", "Java", 1250.5, startDate));
        ProjetDetailleResponse updated = controller.updateProjetDetaille(
                new ProjetDetailleRequest(2L, "Deploy service", "Docker", 950.0, startDate));

        ArgumentCaptor<ProjetDetaille> addCaptor = ArgumentCaptor.forClass(ProjetDetaille.class);
        ArgumentCaptor<ProjetDetaille> updateCaptor = ArgumentCaptor.forClass(ProjetDetaille.class);
        verify(service).addProjetDetaille(addCaptor.capture());
        verify(service).updateProjetDetaille(updateCaptor.capture());
        assertNull(addCaptor.getValue().getId());
        assertEquals("Build pipeline", addCaptor.getValue().getDescription());
        assertEquals("Java", addCaptor.getValue().getTechnologie());
        assertEquals(1250.5, addCaptor.getValue().getCoutProvisoire());
        assertEquals(startDate, addCaptor.getValue().getDateDebut());
        assertEquals(2L, updateCaptor.getValue().getId());
        assertEquals("Deploy service", updateCaptor.getValue().getDescription());
        assertEquals("Docker", updateCaptor.getValue().getTechnologie());
        assertEquals(950.0, updateCaptor.getValue().getCoutProvisoire());
        assertEquals(startDate, updateCaptor.getValue().getDateDebut());
        assertEquals(1L, added.id());
        assertEquals("Build pipeline", added.description());
        assertEquals("Java", added.technologie());
        assertEquals(1250.5, added.coutProvisoire());
        assertEquals(startDate, added.dateDebut());
        assertEquals(2L, updated.id());
        assertEquals("Deploy service", updated.description());
        assertEquals("Docker", updated.technologie());
        assertEquals(950.0, updated.coutProvisoire());
        assertEquals(startDate, updated.dateDebut());
    }

    @Test
    void getAllAndByProjectMapListsAndGetByIdHandlesMissingEntity() {
        ProjetDetaille detaille = ProjetDetaille.builder()
                .id(3L)
                .description("Build")
                .technologie("Maven")
                .coutProvisoire(400.0)
                .dateDebut(LocalDate.of(2026, 1, 1))
                .build();
        when(service.getAllProjetsDetailles()).thenReturn(List.of(detaille));
        when(service.getProjetDetaillesByProjet(5L)).thenReturn(List.of(detaille));
        when(service.getProjetDetailleById(3L)).thenReturn(detaille);
        when(service.getProjetDetailleById(4L)).thenReturn(null);

        List<ProjetDetailleResponse> all = controller.getAllProjetsDetailles();
        List<ProjetDetailleResponse> byProject = controller.getProjetDetaillesByProjet(5L);
        ProjetDetailleResponse found = controller.getProjetDetailleById(3L);
        ProjetDetailleResponse missing = controller.getProjetDetailleById(4L);

        ProjetDetailleResponse expected = new ProjetDetailleResponse(
                3L, "Build", "Maven", 400.0, LocalDate.of(2026, 1, 1));
        assertEquals(List.of(expected), all);
        assertEquals(List.of(expected), byProject);
        assertEquals(expected, found);
        assertNull(missing);
    }

    @Test
    void assignAndDeleteDelegateToServiceAndMapAssignmentResponse() {
        ProjetDetaille detaille = ProjetDetaille.builder()
                .id(7L)
                .description("Test")
                .technologie("JUnit")
                .coutProvisoire(75.0)
                .dateDebut(LocalDate.of(2026, 2, 1))
                .build();
        when(service.assignProjetDetailleToProjet(7L, 8L)).thenReturn(detaille);

        ProjetDetailleResponse result = controller.assignProjetDetailleToProjet(7L, 8L);
        controller.deleteProjetDetaille(7L);

        assertEquals(7L, result.id());
        assertEquals("Test", result.description());
        verify(service).assignProjetDetailleToProjet(7L, 8L);
        verify(service).deleteProjetDetaille(7L);
    }
}
