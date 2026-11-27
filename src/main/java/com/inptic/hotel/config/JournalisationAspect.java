package com.inptic.hotel.config;

import com.inptic.hotel.entity.Facture;
import com.inptic.hotel.entity.Reservation;
import com.inptic.hotel.entity.Sejour;
import com.inptic.hotel.service.JournalService;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
public class JournalisationAspect {

    private static final Logger log = LoggerFactory.getLogger(JournalisationAspect.class);

    private final JournalService journal;

    @AfterReturning(pointcut = "execution(* com.inptic.hotel.service.ReservationService.creer(..))",
            returning = "r")
    public void reservationCreee(Reservation r) {
        noter("RESERVATION_CREEE", "Réservation n°" + r.getId()
                + " du " + r.getDateArrivee() + " au " + r.getDateDepart());
    }

    @AfterReturning("execution(* com.inptic.hotel.service.ReservationService.annuler(..)) && args(id)")
    public void reservationAnnulee(Long id) {
        noter("RESERVATION_ANNULEE", "Réservation n°" + id);
    }

    @AfterReturning(pointcut = "execution(* com.inptic.hotel.service.SejourService.checkIn(..))",
            returning = "s")
    public void checkInEffectue(Sejour s) {
        noter("CHECK_IN", "Séjour n°" + s.getId());
    }

    @AfterReturning("execution(* com.inptic.hotel.service.SejourService.ajouterService(..)) "
            + "&& args(sejourId, serviceId, quantite)")
    public void serviceAjoute(Long sejourId, Long serviceId, int quantite) {
        noter("SERVICE_AJOUTE", "Séjour n°" + sejourId + ", service n°" + serviceId + ", quantité " + quantite);
    }

    @AfterReturning(pointcut = "execution(* com.inptic.hotel.service.SejourService.checkOut(..))",
            returning = "f")
    public void checkOutEffectue(Facture f) {
        noter("CHECK_OUT", "Facture " + f.getNumero() + ", total " + f.getTotal() + " FCFA");
    }

    @AfterReturning("execution(* com.inptic.hotel.service.FactureService.encaisser(..)) && args(id)")
    public void factureEncaissee(Long id) {
        noter("FACTURE_PAYEE", "Facture n°" + id);
    }

    private void noter(String action, String detail) {
        try {
            journal.enregistrer(action, detail);
            log.info("[JOURNAL] {} - {}", action, detail);
        } catch (Exception e) {
            log.warn("Journalisation impossible pour {} : {}", action, e.getMessage());
        }
    }
}