package com.inptic.hotel.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "journal_action")
@Getter @Setter
public class JournalAction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // QUAND
    @Column(name = "date_action", nullable = false)
    private LocalDateTime dateAction;

    // QUI
    @Column(nullable = false)
    private String utilisateur;

    // QUOI
    @Column(nullable = false)
    private String action;

    @Column(length = 500)
    private String detail;
}