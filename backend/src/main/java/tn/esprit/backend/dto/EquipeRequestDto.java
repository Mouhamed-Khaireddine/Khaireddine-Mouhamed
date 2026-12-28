package tn.esprit.backend.dto;
import lombok.Data;
@Data
public class EquipeRequestDto {
    private Long id;
    private String nom;
    private String specialite;
    private EntityReferenceDto entreprise;
}
