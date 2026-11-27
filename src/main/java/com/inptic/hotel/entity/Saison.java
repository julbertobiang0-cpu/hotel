package com.inptic.hotel.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "saison")
@Getter @Setter
public class Saison {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom de la saison est obligatoire")
    private String nom; // ex : Haute saison 2026

    @NotNull(message = "La date de début est obligatoire")
    @Column(name = "date_debut")
    private LocalDate dateDebut;

    @NotNull(message = "La date de fin est obligatoire")
    @Column(name = "date_fin")
    private LocalDate dateFin;

    // 1.00 = tarif normal, 1.30 = +30 % en haute saison
    @NotNull(message = "Le coefficient est obligatoire")
    @DecimalMin(value = "0.1", message = "Le coefficient doit être positif")
    @Column(nullable = false)
    private BigDecimal coefficient = BigDecimal.ONE;
}