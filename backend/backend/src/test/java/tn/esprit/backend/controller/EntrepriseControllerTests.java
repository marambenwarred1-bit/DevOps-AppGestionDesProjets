package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import tn.esprit.backend.dto.EntrepriseRequest;
import tn.esprit.backend.dto.EntrepriseResponse;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.service.IEntrepriseService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EntrepriseControllerTests {

    private final IEntrepriseService service = mock(IEntrepriseService.class);
    private final EntrepriseController controller = new EntrepriseController(service);

    @Test
    void addAndUpdateMapRequestAndResponseDtos() {
        when(service.addEntreprise(any(Entreprise.class))).thenAnswer(invocation -> {
            Entreprise request = invocation.getArgument(0);
            return Entreprise.builder()
                    .id(1L)
                    .nom(request.getNom())
                    .adresse(request.getAdresse())
                    .build();
        });
        when(service.updateEntreprise(any(Entreprise.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EntrepriseResponse added = controller.addEntreprise(new EntrepriseRequest(null, "Esprit", "Tunis"));
        EntrepriseResponse updated = controller.updateEntreprise(new EntrepriseRequest(2L, "Esprit", "Ariana"));

        ArgumentCaptor<Entreprise> addCaptor = ArgumentCaptor.forClass(Entreprise.class);
        ArgumentCaptor<Entreprise> updateCaptor = ArgumentCaptor.forClass(Entreprise.class);
        verify(service).addEntreprise(addCaptor.capture());
        verify(service).updateEntreprise(updateCaptor.capture());
        assertNull(addCaptor.getValue().getId());
        assertEquals("Esprit", addCaptor.getValue().getNom());
        assertEquals("Tunis", addCaptor.getValue().getAdresse());
        assertEquals(2L, updateCaptor.getValue().getId());
        assertEquals("Ariana", updateCaptor.getValue().getAdresse());
        assertEquals(1L, added.id());
        assertEquals("Esprit", added.nom());
        assertEquals(2L, updated.id());
        assertEquals("Ariana", updated.adresse());
    }

    @Test
    void getAllMapsEachEntityAndGetByIdHandlesMissingEntity() {
        Entreprise entreprise = Entreprise.builder().id(3L).nom("Example").adresse("Sfax").build();
        when(service.getAllEntreprises()).thenReturn(List.of(entreprise));
        when(service.getEntrepriseById(3L)).thenReturn(entreprise);
        when(service.getEntrepriseById(4L)).thenReturn(null);

        List<EntrepriseResponse> result = controller.getAllEntreprises();
        EntrepriseResponse found = controller.getEntrepriseById(3L);
        EntrepriseResponse missing = controller.getEntrepriseById(4L);

        assertEquals(List.of(new EntrepriseResponse(3L, "Example", "Sfax")), result);
        assertEquals("Example", found.nom());
        assertNull(missing);
    }

    @Test
    void deleteDelegatesToService() {
        controller.deleteEntreprise(9L);

        verify(service).deleteEntreprise(9L);
    }
}
