package com.inptic.hotel.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservation")
@Getter @Setter
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Le client est obligatoire")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id")
    private Client client;

    @NotNull(message = "La chambre est obligatoire")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "chambre_id")
    private Chambre chambre;

    @NotNull(message = "La date d'arrivée est obligatoire")
    @Column(name = "date_arrivee")
    private LocalDate dateArrivee;

    @NotNull(message = "La date de départ est obligatoire")
    @Column(name = "date_depart")
    private LocalDate dateDepart;

    @Min(value = 1, message = "Au moins 1 personne")
    @Column(name = "nb_personnes")
    private int nbPersonnes = 1;

    @Column(name = "montant_total")
    private BigDecimal montantTotal;

    private BigDecimal acompte; // 30 % du total (règle R2)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutReservation statut = StatutReservation.CONFIRMEE;

    @Column(name = "date_creation")
    private LocalDateTime dateCreation = LocalDateTime.now();
}