package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import tn.esprit.backend.dto.ProjetRequest;
import tn.esprit.backend.dto.ProjetResponse;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.service.IProjetService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProjetControllerTests {

    private final IProjetService service = mock(IProjetService.class);
    private final ProjetController controller = new ProjetController(service);

    @Test
    void addAndUpdateMapRequestAndResponseDtos() {
        when(service.addProjet(any(Projet.class))).thenAnswer(invocation -> {
            Projet request = invocation.getArgument(0);
            return Projet.builder().id(1L).sujet(request.getSujet()).build();
        });
        when(service.updateProjet(any(Projet.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProjetResponse added = controller.addProjet(new ProjetRequest(null, "Pipeline"));
        ProjetResponse updated = controller.updateProjet(new ProjetRequest(2L, "Release"));

        ArgumentCaptor<Projet> addCaptor = ArgumentCaptor.forClass(Projet.class);
        ArgumentCaptor<Projet> updateCaptor = ArgumentCaptor.forClass(Projet.class);
        verify(service).addProjet(addCaptor.capture());
        verify(service).updateProjet(updateCaptor.capture());
        assertNull(addCaptor.getValue().getId());
        assertEquals("Pipeline", addCaptor.getValue().getSujet());
        assertEquals(2L, updateCaptor.getValue().getId());
        assertEquals("Release", updateCaptor.getValue().getSujet());
        assertEquals(1L, added.id());
        assertEquals("Pipeline", added.sujet());
        assertEquals(2L, updated.id());
        assertEquals("Release", updated.sujet());
    }

    @Test
    void getAllMapsEntitiesAndGetByIdHandlesMissingEntity() {
        Projet projet = Projet.builder().id(3L).sujet("Deploy").build();
        when(service.getAllProjets()).thenReturn(List.of(projet));
        when(service.getProjetById(3L)).thenReturn(projet);
        when(service.getProjetById(4L)).thenReturn(null);

        List<ProjetResponse> result = controller.getAllProjets();
        ProjetResponse found = controller.getProjetById(3L);
        ProjetResponse missing = controller.getProjetById(4L);

        assertEquals(List.of(new ProjetResponse(3L, "Deploy")), result);
        assertEquals("Deploy", found.sujet());
        assertNull(missing);
    }

    @Test
    void deleteDelegatesToService() {
        controller.deleteProjet(9L);

        verify(service).deleteProjet(9L);
    }
}
