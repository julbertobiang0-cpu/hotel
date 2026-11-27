package com.inptic.hotel.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "facture")
@Getter @Setter
public class Facture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sejour_id", nullable = false, unique = true)
    private Sejour sejour;

    @Column(nullable = false, unique = true)
    private String numero;

    @Column(name = "date_emission", nullable = false)
    private LocalDateTime dateEmission;

    @Column(name = "montant_hebergement", nullable = false)
    private BigDecimal montantHebergement;

    @Column(name = "montant_services", nullable = false)
    private BigDecimal montantServices;

    @Column(nullable = false)
    private BigDecimal total;

    @Column(name = "acompte_verse", nullable = false)
    private BigDecimal acompteVerse;

    @Column(name = "reste_a_payer", nullable = false)
    private BigDecimal resteAPayer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutFacture statut = StatutFacture.EMISE;
}