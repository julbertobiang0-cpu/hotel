package com.inptic.hotel.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "chambre")
@Getter @Setter
public class Chambre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le numéro de chambre est obligatoire")
    @Column(nullable = false, unique = true)
    private String numero;

    private int etage;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutChambre statut = StatutChambre.LIBRE;

    @NotNull(message = "Le type de chambre est obligatoire")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "type_chambre_id")
    private TypeChambre typeChambre;
}