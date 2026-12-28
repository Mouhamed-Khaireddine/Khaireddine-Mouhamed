package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.backend.dto.ProjetDetailleRequestDto;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IProjetDetailleService;
import java.util.List;

@RestController
@RequestMapping("/projet-detaille")
@AllArgsConstructor
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:4201", "http://localhost:4202", "http://localhost:4203"})
public class ProjetDetailleController {
    private final IProjetDetailleService projetDetailleService;

    private ProjetDetaille toEntity(ProjetDetailleRequestDto dto) {
        ProjetDetaille entity = new ProjetDetaille();
        entity.setId(dto.getId());
        entity.setDescription(dto.getDescription());
        entity.setTechnologie(dto.getTechnologie());
        entity.setCoutProvisoire(dto.getCoutProvisoire());
        entity.setDateDebut(dto.getDateDebut());
        if (dto.getProjet() != null && dto.getProjet().getId() != null) {
            Projet projet = new Projet();
            projet.setId(dto.getProjet().getId());
            entity.setProjet(projet);
        }
        return entity;
    }

    @PostMapping("/add")
    public ProjetDetaille addProjetDetaille(@RequestBody ProjetDetailleRequestDto dto) {
        return projetDetailleService.addProjetDetaille(toEntity(dto));
    }

    @PutMapping("/update")
    public ProjetDetaille updateProjetDetaille(@RequestBody ProjetDetailleRequestDto dto) {
        return projetDetailleService.updateProjetDetaille(toEntity(dto));
    }

    @DeleteMapping("/delete/{id}")
    public void deleteProjetDetaille(@PathVariable Long id) {
        projetDetailleService.deleteProjetDetaille(id);
    }

    @GetMapping("/get/{id}")
    public ProjetDetaille getProjetDetailleById(@PathVariable Long id) {
        return projetDetailleService.getProjetDetailleById(id);
    }

    @GetMapping("/all")
    public List<ProjetDetaille> getAllProjetsDetailles() {
        return projetDetailleService.getAllProjetsDetailles();
    }

    @GetMapping("/by-projet/{projetId}")
    public List<ProjetDetaille> getProjetDetaillesByProjet(@PathVariable Long projetId) {
        return projetDetailleService.getProjetDetaillesByProjet(projetId);
    }

    @PutMapping("/assign-projet/{projetDetailleId}/{projetId}")
    public ProjetDetaille assignProjetDetailleToProjet(@PathVariable Long projetDetailleId, @PathVariable Long projetId) {
        return projetDetailleService.assignProjetDetailleToProjet(projetDetailleId, projetId);
    }
}
