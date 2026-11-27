package com.inptic.hotel.service;

import com.inptic.hotel.entity.*;
import com.inptic.hotel.exception.RegleGestionException;
import com.inptic.hotel.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SejourServiceTest {

    @Mock SejourRepository sejourRepo;
    @Mock ReservationRepository reservationRepo;
    @Mock ServiceAnnexeRepository serviceRepo;
    @Mock ServiceConsommeRepository consoRepo;
    @Mock FactureRepository factureRepo;

    @InjectMocks SejourService service;

    @Test
    void test7_refuseLeCheckInAvantLaDateDArrivee() {
        Reservation r = new Reservation();
        r.setStatut(StatutReservation.CONFIRMEE);
        r.setDateArrivee(LocalDate.now().plusDays(3));
        when(reservationRepo.findById(1L)).thenReturn(Optional.of(r));

        RegleGestionException e = assertThrows(RegleGestionException.class, () -> service.checkIn(1L));
        assertTrue(e.getMessage().contains("date d'arrivée"));
    }

    @Test
    void test8_checkOutGenereLaFactureEtLibereLaChambre() {
        Chambre chambre = new Chambre();
        chambre.setStatut(StatutChambre.OCCUPEE);

        Reservation r = new Reservation();
        r.setStatut(StatutReservation.EN_COURS);
        r.setChambre(chambre);
        r.setMontantTotal(new BigDecimal("50000"));
        r.setAcompte(new BigDecimal("15000"));

        Sejour s = new Sejour();
        s.setReservation(r);

        ServiceConsomme conso = new ServiceConsomme();
        conso.setQuantite(2);
        conso.setPrixUnitaire(new BigDecimal("3000"));

        when(sejourRepo.findById(1L)).thenReturn(Optional.of(s));
        when(consoRepo.findBySejourIdOrderByDateConsoAsc(1L)).thenReturn(List.of(conso));
        when(factureRepo.count()).thenReturn(0L);
        when(factureRepo.save(any(Facture.class))).thenAnswer(i -> i.getArgument(0));

        Facture f = service.checkOut(1L);

        // total = 50 000 + 6 000 = 56 000 ; reste = 56 000 - 15 000 = 41 000
        assertEquals(0, new BigDecimal("56000").compareTo(f.getTotal()));
        assertEquals(0, new BigDecimal("41000").compareTo(f.getResteAPayer()));
        assertEquals(StatutChambre.A_NETTOYER, chambre.getStatut());
        assertEquals(StatutReservation.TERMINEE, r.getStatut());
        assertNotNull(s.getDateCheckOut());
    }
}