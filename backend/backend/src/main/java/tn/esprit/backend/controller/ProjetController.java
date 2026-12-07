package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.backend.dto.ProjetRequest;
import tn.esprit.backend.dto.ProjetResponse;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.service.IProjetService;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/projet")
@AllArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class ProjetController {

    IProjetService projetService;

    @PostMapping("/add")
    public ProjetResponse addProjet(@RequestBody ProjetRequest request) {
        return toResponse(projetService.addProjet(toEntity(request)));
    }

    @PutMapping("/update")
    public ProjetResponse updateProjet(@RequestBody ProjetRequest request) {
        return toResponse(projetService.updateProjet(toEntity(request)));
    }

    @DeleteMapping("/delete/{id}")
    public void deleteProjet(@PathVariable Long id) {
        projetService.deleteProjet(id);
    }

    @GetMapping("/get/{id}")
    public ProjetResponse getProjetById(@PathVariable Long id) {
        return toResponse(projetService.getProjetById(id));
    }

    @GetMapping("/all")
    public List<ProjetResponse> getAllProjets() {
        return projetService.getAllProjets().stream()
                .map(ProjetController::toResponse)
                .toList();
    }

    private static Projet toEntity(ProjetRequest request) {
        return Projet.builder()
                .id(request.id())
                .sujet(request.sujet())
                .build();
    }

    private static ProjetResponse toResponse(Projet projet) {
        if (Objects.isNull(projet)) {
            return null;
        }
        return new ProjetResponse(projet.getId(), projet.getSujet());
    }
}
