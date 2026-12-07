package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.backend.dto.EntrepriseRequest;
import tn.esprit.backend.dto.EntrepriseResponse;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.service.IEntrepriseService;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/entreprise")
@AllArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class EntrepriseController {

    IEntrepriseService entrepriseService;

    @PostMapping("/add")
    public EntrepriseResponse addEntreprise(@RequestBody EntrepriseRequest request) {
        return toResponse(entrepriseService.addEntreprise(toEntity(request)));
    }

    @PutMapping("/update")
    public EntrepriseResponse updateEntreprise(@RequestBody EntrepriseRequest request) {
        return toResponse(entrepriseService.updateEntreprise(toEntity(request)));
    }

    @DeleteMapping("/delete/{id}")
    public void deleteEntreprise(@PathVariable Long id) {
        entrepriseService.deleteEntreprise(id);
    }

    @GetMapping("/get/{id}")
    public EntrepriseResponse getEntrepriseById(@PathVariable Long id) {
        return toResponse(entrepriseService.getEntrepriseById(id));
    }

    @GetMapping("/all")
    public List<EntrepriseResponse> getAllEntreprises() {
        return entrepriseService.getAllEntreprises().stream()
                .map(EntrepriseController::toResponse)
                .toList();
    }

    private static Entreprise toEntity(EntrepriseRequest request) {
        return Entreprise.builder()
                .id(request.id())
                .nom(request.nom())
                .adresse(request.adresse())
                .build();
    }

    private static EntrepriseResponse toResponse(Entreprise entreprise) {
        if (Objects.isNull(entreprise)) {
            return null;
        }
        return new EntrepriseResponse(entreprise.getId(), entreprise.getNom(), entreprise.getAdresse());
    }
}
