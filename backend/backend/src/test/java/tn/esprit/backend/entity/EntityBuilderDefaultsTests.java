package tn.esprit.backend.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EntityBuilderDefaultsTests {

    @Test
    void builderKeepsRelationshipCollectionsInitialized() {
        assertNotNull(Entreprise.builder().build().getEquipes());
        assertTrue(Entreprise.builder().build().getEquipes().isEmpty());

        assertNotNull(Equipe.builder().build().getProjets());
        assertTrue(Equipe.builder().build().getProjets().isEmpty());

        assertNotNull(Projet.builder().build().getEquipes());
        assertTrue(Projet.builder().build().getEquipes().isEmpty());
        assertNotNull(Projet.builder().build().getProjetsDetailles());
        assertTrue(Projet.builder().build().getProjetsDetailles().isEmpty());
    }
}
