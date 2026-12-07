package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.backend.dto.ProjetDetailleRequest;
import tn.esprit.backend.dto.ProjetDetailleResponse;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IProjetDetailleService;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/projet-detaille")
@AllArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class ProjetDetailleController {

    IProjetDetailleService projetDetailleService;

    @PostMapping("/add")
    public ProjetDetailleResponse addProjetDetaille(@RequestBody ProjetDetailleRequest request) {
        return toResponse(projetDetailleService.addProjetDetaille(toEntity(request)));
    }

    @PutMapping("/update")
    public ProjetDetailleResponse updateProjetDetaille(@RequestBody ProjetDetailleRequest request) {
        return toResponse(projetDetailleService.updateProjetDetaille(toEntity(request)));
    }

    @DeleteMapping("/delete/{id}")
    public void deleteProjetDetaille(@PathVariable Long id) {
        projetDetailleService.deleteProjetDetaille(id);
    }

    @GetMapping("/get/{id}")
    public ProjetDetailleResponse getProjetDetailleById(@PathVariable Long id) {
        return toResponse(projetDetailleService.getProjetDetailleById(id));
    }

    @GetMapping("/all")
    public List<ProjetDetailleResponse> getAllProjetsDetailles() {
        return projetDetailleService.getAllProjetsDetailles().stream()
                .map(ProjetDetailleController::toResponse)
                .toList();
    }

    @GetMapping("/by-projet/{projetId}")
    public List<ProjetDetailleResponse> getProjetDetaillesByProjet(@PathVariable Long projetId) {
        return projetDetailleService.getProjetDetaillesByProjet(projetId).stream()
                .map(ProjetDetailleController::toResponse)
                .toList();
    }

    @PutMapping("/assign-projet/{projetDetailleId}/{projetId}")
    public ProjetDetailleResponse assignProjetDetailleToProjet(
            @PathVariable Long projetDetailleId,
            @PathVariable Long projetId
    ) {
        return toResponse(projetDetailleService.assignProjetDetailleToProjet(projetDetailleId, projetId));
    }

    private static ProjetDetaille toEntity(ProjetDetailleRequest request) {
        return ProjetDetaille.builder()
                .id(request.id())
                .description(request.description())
                .technologie(request.technologie())
                .coutProvisoire(request.coutProvisoire())
                .dateDebut(request.dateDebut())
                .build();
    }

    private static ProjetDetailleResponse toResponse(ProjetDetaille projetDetaille) {
        if (Objects.isNull(projetDetaille)) {
            return null;
        }
        return new ProjetDetailleResponse(
                projetDetaille.getId(),
                projetDetaille.getDescription(),
                projetDetaille.getTechnologie(),
                projetDetaille.getCoutProvisoire(),
                projetDetaille.getDateDebut());
    }
}
