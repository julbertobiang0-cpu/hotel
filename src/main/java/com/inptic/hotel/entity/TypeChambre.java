package com.inptic.hotel.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "type_chambre")
@Getter @Setter
public class TypeChambre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le libellé est obligatoire")
    @Column(nullable = false, unique = true)
    private String libelle;

    private String description;

    @Min(value = 1, message = "La capacité doit être d'au moins 1 personne")
    private int capacite;

    @NotNull(message = "Le prix de base est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false, message = "Le prix doit être supérieur à 0")
    @Column(name = "prix_base", nullable = false)
    private BigDecimal prixBase; // prix par nuit en FCFA (basse saison)
}