package com.inptic.hotel.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class Indicateurs {
    private final long totalChambres;
    private final long chambresOccupees;
    private final long chambresLibres;
    private final int tauxOccupation;
    private final long arriveesDuJour;
    private final long departsDuJour;
    private final long sejoursEnCours;
    private final BigDecimal chiffreAffaires;
    private final BigDecimal impayes;
}