package com.inptic.hotel.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "sejour")
@Getter @Setter
public class Sejour {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reservation_id", nullable = false, unique = true)
    private Reservation reservation;

    @Column(name = "date_check_in", nullable = false)
    private LocalDateTime dateCheckIn;

    @Column(name = "date_check_out")
    private LocalDateTime dateCheckOut;
}