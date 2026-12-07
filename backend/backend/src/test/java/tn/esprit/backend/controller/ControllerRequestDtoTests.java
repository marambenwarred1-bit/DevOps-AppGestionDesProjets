package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import tn.esprit.backend.dto.EntityReferenceRequest;
import tn.esprit.backend.dto.EquipeRequest;
import tn.esprit.backend.dto.EquipeResponse;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ControllerRequestDtoTests {

    @Test
    void addEquipeMapsRelationshipRequestAndResponseDtos() {
        IEquipeService equipeService = mock(IEquipeService.class);
        when(equipeService.addEquipe(any(Equipe.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        EquipeController controller = new EquipeController(equipeService);

        EquipeResponse response = controller.addEquipe(
                new EquipeRequest(null, "Platform", "DevOps", new EntityReferenceRequest(12L)));

        var savedEquipe = org.mockito.ArgumentCaptor.forClass(Equipe.class);
        verify(equipeService).addEquipe(savedEquipe.capture());
        assertEquals("Platform", savedEquipe.getValue().getNom());
        assertEquals(12L, savedEquipe.getValue().getEntreprise().getId());
        assertEquals("Platform", response.nom());
        assertEquals(12L, response.entreprise().id());
    }

    @Test
    void updateWithoutEntrepriseAndMissingGetReturnNullRelationshipsSafely() {
        IEquipeService equipeService = mock(IEquipeService.class);
        when(equipeService.updateEquipe(any(Equipe.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(equipeService.getEquipeById(99L)).thenReturn(null);
        EquipeController controller = new EquipeController(equipeService);

        EquipeResponse updated = controller.updateEquipe(new EquipeRequest(3L, "Platform", "SRE", null));
        EquipeResponse missing = controller.getEquipeById(99L);

        var savedEquipe = org.mockito.ArgumentCaptor.forClass(Equipe.class);
        verify(equipeService).updateEquipe(savedEquipe.capture());
        assertEquals(3L, savedEquipe.getValue().getId());
        assertNull(savedEquipe.getValue().getEntreprise());
        assertNull(updated.entreprise());
        assertNull(missing);
    }

    @Test
    void listsAndAssignmentEndpointsMapNestedEntrepriseAndDeleteDelegates() {
        IEquipeService equipeService = mock(IEquipeService.class);
        Entreprise entreprise = Entreprise.builder().id(12L).nom("Esprit").adresse("Tunis").build();
        Equipe equipe = Equipe.builder()
                .id(4L)
                .nom("Platform")
                .specialite("DevOps")
                .entreprise(entreprise)
                .build();
        when(equipeService.getAllEquipes()).thenReturn(List.of(equipe));
        when(equipeService.getEquipesByEntreprise(12L)).thenReturn(List.of(equipe));
        when(equipeService.assignEquipeToEntreprise(4L, 12L)).thenReturn(equipe);
        when(equipeService.assignEquipeToProjet(4L, 8L)).thenReturn(equipe);
        EquipeController controller = new EquipeController(equipeService);

        List<EquipeResponse> all = controller.getAllEquipes();
        List<EquipeResponse> byEntreprise = controller.getEquipesByEntreprise(12L);
        EquipeResponse assignedEntreprise = controller.assignEquipeToEntreprise(4L, 12L);
        EquipeResponse assignedProjet = controller.assignEquipeToProjet(4L, 8L);
        controller.deleteEquipe(4L);

        assertEquals(12L, all.get(0).entreprise().id());
        assertEquals("Esprit", all.get(0).entreprise().nom());
        assertEquals("Tunis", all.get(0).entreprise().adresse());
        assertEquals(4L, byEntreprise.get(0).id());
        assertEquals(12L, assignedEntreprise.entreprise().id());
        assertEquals(12L, assignedProjet.entreprise().id());
        verify(equipeService).getEquipesByEntreprise(12L);
        verify(equipeService).deleteEquipe(4L);
    }
}