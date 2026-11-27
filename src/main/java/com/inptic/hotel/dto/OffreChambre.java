package com.inptic.hotel.dto;

import com.inptic.hotel.entity.Chambre;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class OffreChambre {
    private final Chambre chambre;
    private final BigDecimal montant;
    private final BigDecimal acompte;
}