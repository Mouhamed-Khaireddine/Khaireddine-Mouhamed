package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.backend.dto.EquipeRequestDto;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEquipeService;
import java.util.List;

@RestController
@RequestMapping("/equipe")
@AllArgsConstructor
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:4201", "http://localhost:4202", "http://localhost:4203"})
public class EquipeController {
    private final IEquipeService equipeService;

    private Equipe toEntity(EquipeRequestDto dto) {
        Equipe entity = new Equipe();
        entity.setId(dto.getId());
        entity.setNom(dto.getNom());
        entity.setSpecialite(dto.getSpecialite());
        if (dto.getEntreprise() != null && dto.getEntreprise().getId() != null) {
            Entreprise entreprise = new Entreprise();
            entreprise.setId(dto.getEntreprise().getId());
            entity.setEntreprise(entreprise);
        }
        return entity;
    }

    @PostMapping("/add")
    public Equipe addEquipe(@RequestBody EquipeRequestDto dto) {
        return equipeService.addEquipe(toEntity(dto));
    }

    @PutMapping("/update")
    public Equipe updateEquipe(@RequestBody EquipeRequestDto dto) {
        return equipeService.updateEquipe(toEntity(dto));
    }

    @DeleteMapping("/delete/{id}")
    public void deleteEquipe(@PathVariable Long id) {
        equipeService.deleteEquipe(id);
    }

    @GetMapping("/get/{id}")
    public Equipe getEquipeById(@PathVariable Long id) {
        return equipeService.getEquipeById(id);
    }

    @GetMapping("/all")
    public List<Equipe> getAllEquipes() {
        return equipeService.getAllEquipes();
    }

    @GetMapping("/by-entreprise/{entrepriseId}")
    public List<Equipe> getEquipesByEntreprise(@PathVariable Long entrepriseId) {
        return equipeService.getEquipesByEntreprise(entrepriseId);
    }

    @PutMapping("/assign-entreprise/{equipeId}/{entrepriseId}")
    public Equipe assignEquipeToEntreprise(@PathVariable Long equipeId, @PathVariable Long entrepriseId) {
        return equipeService.assignEquipeToEntreprise(equipeId, entrepriseId);
    }

    @PutMapping("/assign-projet/{equipeId}/{projetId}")
    public Equipe assignEquipeToProjet(@PathVariable Long equipeId, @PathVariable Long projetId) {
        return equipeService.assignEquipeToProjet(equipeId, projetId);
    }
}
