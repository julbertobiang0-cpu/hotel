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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock ReservationRepository reservationRepo;
    @Mock ChambreRepository chambreRepo;
    @Mock ClientRepository clientRepo;
    @Mock SaisonRepository saisonRepo;

    @InjectMocks ReservationService service;

    private final LocalDate arrivee = LocalDate.now().plusDays(10);

    private Chambre chambreStandard() {
        TypeChambre type = new TypeChambre();
        type.setLibelle("Standard");
        type.setCapacite(2);
        type.setPrixBase(new BigDecimal("25000"));

        Chambre c = new Chambre();
        c.setNumero("101");
        c.setStatut(StatutChambre.LIBRE);
        c.setTypeChambre(type);
        return c;
    }

    private void preparerClientEtChambre() {
        when(clientRepo.findById(1L)).thenReturn(Optional.of(new Client()));
        when(chambreRepo.findWithTypeChambreById(1L)).thenReturn(Optional.of(chambreStandard()));
    }

    @Test
    void test1_refuseUneDateDeDepartAvantLArrivee() {
        RegleGestionException e = assertThrows(RegleGestionException.class,
                () -> service.creer(1L, 1L, arrivee, arrivee.minusDays(2), 1));
        assertTrue(e.getMessage().contains("départ"));
    }

    @Test
    void test2_refuseUneReservationQuiSeChevauche_R1() {
        preparerClientEtChambre();
        when(reservationRepo.compterChevauchements(eq(1L), any(), any(), any())).thenReturn(1L);

        RegleGestionException e = assertThrows(RegleGestionException.class,
                () -> service.creer(1L, 1L, arrivee, arrivee.plusDays(3), 2));
        assertTrue(e.getMessage().contains("déjà réservée"));
    }

    @Test
    void test3_calculeUnAcompteDe30Pourcent_R2() {
        preparerClientEtChambre();
        when(reservationRepo.compterChevauchements(eq(1L), any(), any(), any())).thenReturn(0L);
        when(saisonRepo.findAll()).thenReturn(List.of());
        when(reservationRepo.save(any(Reservation.class))).thenAnswer(i -> i.getArgument(0));

        // 3 nuits x 25 000 = 75 000 ; acompte 30 % = 22 500
        Reservation r = service.creer(1L, 1L, arrivee, arrivee.plusDays(3), 2);

        assertEquals(0, new BigDecimal("75000").compareTo(r.getMontantTotal()));
        assertEquals(0, new BigDecimal("22500").compareTo(r.getAcompte()));
        assertEquals(StatutReservation.CONFIRMEE, r.getStatut());
    }

    @Test
    void test4_appliqueLeTarifDeHauteSaison_R3() {
        preparerClientEtChambre();
        when(reservationRepo.compterChevauchements(eq(1L), any(), any(), any())).thenReturn(0L);
        when(reservationRepo.save(any(Reservation.class))).thenAnswer(i -> i.getArgument(0));

        Saison haute = new Saison();
        haute.setNom("Haute saison");
        haute.setDateDebut(arrivee.minusDays(5));
        haute.setDateFin(arrivee.plusDays(30));
        haute.setCoefficient(new BigDecimal("1.30"));
        when(saisonRepo.findAll()).thenReturn(List.of(haute));

        // 2 nuits x 25 000 x 1,30 = 65 000 ; acompte = 19 500
        Reservation r = service.creer(1L, 1L, arrivee, arrivee.plusDays(2), 2);

        assertEquals(0, new BigDecimal("65000").compareTo(r.getMontantTotal()));
        assertEquals(0, new BigDecimal("19500").compareTo(r.getAcompte()));
    }

    @Test
    void test5_refuseLAnnulationDUneReservationDejaEnCours() {
        Reservation r = new Reservation();
        r.setStatut(StatutReservation.EN_COURS);
        when(reservationRepo.findById(5L)).thenReturn(Optional.of(r));

        assertThrows(RegleGestionException.class, () -> service.annuler(5L));
        assertEquals(StatutReservation.EN_COURS, r.getStatut());
    }

    @Test
    void test6_annuleUneReservationConfirmee() {
        Reservation r = new Reservation();
        r.setStatut(StatutReservation.CONFIRMEE);
        when(reservationRepo.findById(6L)).thenReturn(Optional.of(r));

        service.annuler(6L);

        assertEquals(StatutReservation.ANNULEE, r.getStatut());
    }
}