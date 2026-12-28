package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.backend.dto.ProjetRequestDto;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.service.IProjetService;
import java.util.List;

@RestController
@RequestMapping("/projet")
@AllArgsConstructor
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:4201", "http://localhost:4202", "http://localhost:4203"})
public class ProjetController {
    private final IProjetService projetService;

    private Projet toEntity(ProjetRequestDto dto) {
        Projet entity = new Projet();
        entity.setId(dto.getId());
        entity.setSujet(dto.getSujet());
        return entity;
    }

    @PostMapping("/add")
    public Projet addProjet(@RequestBody ProjetRequestDto dto) {
        return projetService.addProjet(toEntity(dto));
    }

    @PutMapping("/update")
    public Projet updateProjet(@RequestBody ProjetRequestDto dto) {
        return projetService.updateProjet(toEntity(dto));
    }

    @DeleteMapping("/delete/{id}")
    public void deleteProjet(@PathVariable Long id) {
        projetService.deleteProjet(id);
    }

    @GetMapping("/get/{id}")
    public Projet getProjetById(@PathVariable Long id) {
        return projetService.getProjetById(id);
    }

    @GetMapping("/all")
    public List<Projet> getAllProjets() {
        return projetService.getAllProjets();
    }
}
