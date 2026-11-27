package com.inptic.hotel.service;

import com.inptic.hotel.dto.Indicateurs;
import com.inptic.hotel.entity.StatutChambre;
import com.inptic.hotel.entity.StatutFacture;
import com.inptic.hotel.entity.StatutReservation;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
public class TableauDeBordService {

    @PersistenceContext
    private EntityManager em;

    @Transactional(readOnly = true)
    public Indicateurs calculer() {
        LocalDate aujourdhui = LocalDate.now();

        long total = compter("SELECT COUNT(c) FROM Chambre c");
        long occupees = em.createQuery(
                "SELECT COUNT(c) FROM Chambre c WHERE c.statut = :s", Long.class)
                .setParameter("s", StatutChambre.OCCUPEE).getSingleResult();
        long libres = em.createQuery(
                "SELECT COUNT(c) FROM Chambre c WHERE c.statut = :s", Long.class)
                .setParameter("s", StatutChambre.LIBRE).getSingleResult();
        int taux = total == 0 ? 0 : (int) Math.round(occupees * 100.0 / total);

        long arrivees = em.createQuery(
                "SELECT COUNT(r) FROM Reservation r WHERE r.dateArrivee = :d AND r.statut = :s", Long.class)
                .setParameter("d", aujourdhui)
                .setParameter("s", StatutReservation.CONFIRMEE).getSingleResult();
        long departs = em.createQuery(
                "SELECT COUNT(r) FROM Reservation r WHERE r.dateDepart = :d AND r.statut = :s", Long.class)
                .setParameter("d", aujourdhui)
                .setParameter("s", StatutReservation.EN_COURS).getSingleResult();

        long sejours = compter("SELECT COUNT(s) FROM Sejour s WHERE s.dateCheckOut IS NULL");

        BigDecimal ca = em.createQuery(
                "SELECT SUM(f.total) FROM Facture f WHERE f.statut = :s", BigDecimal.class)
                .setParameter("s", StatutFacture.PAYEE).getSingleResult();
        BigDecimal impayes = em.createQuery(
                "SELECT SUM(f.resteAPayer) FROM Facture f WHERE f.statut = :s", BigDecimal.class)
                .setParameter("s", StatutFacture.EMISE).getSingleResult();

        return new Indicateurs(total, occupees, libres, taux, arrivees, departs, sejours,
                ca == null ? BigDecimal.ZERO : ca,
                impayes == null ? BigDecimal.ZERO : impayes);
    }

    private long compter(String jpql) {
        return em.createQuery(jpql, Long.class).getSingleResult();
    }
}