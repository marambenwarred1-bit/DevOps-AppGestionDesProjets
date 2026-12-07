package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.backend.dto.EntrepriseResponse;
import tn.esprit.backend.dto.EntityReferenceRequest;
import tn.esprit.backend.dto.EquipeRequest;
import tn.esprit.backend.dto.EquipeResponse;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/equipe")
@AllArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class EquipeController {

    IEquipeService equipeService;

    @PostMapping("/add")
    public EquipeResponse addEquipe(@RequestBody EquipeRequest request) {
        return toResponse(equipeService.addEquipe(toEntity(request)));
    }

    @PutMapping("/update")
    public EquipeResponse updateEquipe(@RequestBody EquipeRequest request) {
        return toResponse(equipeService.updateEquipe(toEntity(request)));
    }

    @DeleteMapping("/delete/{id}")
    public void deleteEquipe(@PathVariable Long id) {
        equipeService.deleteEquipe(id);
    }

    @GetMapping("/get/{id}")
    public EquipeResponse getEquipeById(@PathVariable Long id) {
        return toResponse(equipeService.getEquipeById(id));
    }

    @GetMapping("/all")
    public List<EquipeResponse> getAllEquipes() {
        return equipeService.getAllEquipes().stream()
                .map(EquipeController::toResponse)
                .toList();
    }

    @GetMapping("/by-entreprise/{entrepriseId}")
    public List<EquipeResponse> getEquipesByEntreprise(@PathVariable Long entrepriseId) {
        return equipeService.getEquipesByEntreprise(entrepriseId).stream()
                .map(EquipeController::toResponse)
                .toList();
    }

    @PutMapping("/assign-entreprise/{equipeId}/{entrepriseId}")
    public EquipeResponse assignEquipeToEntreprise(@PathVariable Long equipeId, @PathVariable Long entrepriseId) {
        return toResponse(equipeService.assignEquipeToEntreprise(equipeId, entrepriseId));
    }

    @PutMapping("/assign-projet/{equipeId}/{projetId}")
    public EquipeResponse assignEquipeToProjet(@PathVariable Long equipeId, @PathVariable Long projetId) {
        return toResponse(equipeService.assignEquipeToProjet(equipeId, projetId));
    }

    private static Equipe toEntity(EquipeRequest request) {
        EntityReferenceRequest entrepriseRequest = request.entreprise();
        Entreprise entreprise = entrepriseRequest == null
                ? null
                : Entreprise.builder().id(entrepriseRequest.id()).build();
        return Equipe.builder()
                .id(request.id())
                .nom(request.nom())
                .specialite(request.specialite())
                .entreprise(entreprise)
                .build();
    }

    private static EquipeResponse toResponse(Equipe equipe) {
        if (Objects.isNull(equipe)) {
            return null;
        }
        Entreprise entreprise = equipe.getEntreprise();
        EntrepriseResponse entrepriseResponse = entreprise == null
                ? null
                : new EntrepriseResponse(entreprise.getId(), entreprise.getNom(), entreprise.getAdresse());
        return new EquipeResponse(
                equipe.getId(), equipe.getNom(), equipe.getSpecialite(), entrepriseResponse);
    }
}
