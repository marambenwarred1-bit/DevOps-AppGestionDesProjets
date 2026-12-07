package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import tn.esprit.backend.dto.EntityReferenceRequest;
import tn.esprit.backend.dto.EquipeRequest;
import tn.esprit.backend.dto.EquipeResponse;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEquipeService;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
}