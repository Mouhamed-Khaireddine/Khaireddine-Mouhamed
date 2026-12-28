package tn.esprit.backend.dto;
import lombok.Data;
import java.time.LocalDate;
@Data
public class ProjetDetailleRequestDto {
    private Long id;
    private String description;
    private String technologie;
    private Double coutProvisoire;
    private LocalDate dateDebut;
    private EntityReferenceDto projet;
}
