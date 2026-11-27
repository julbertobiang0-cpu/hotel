package com.inptic.hotel.repository;

import com.inptic.hotel.entity.Chambre;
import com.inptic.hotel.entity.Reservation;
import com.inptic.hotel.entity.StatutChambre;
import com.inptic.hotel.entity.StatutReservation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @EntityGraph(attributePaths = {"client", "chambre"})
    @Query("SELECT r FROM Reservation r WHERE (:statut IS NULL OR r.statut = :statut)")
    Page<Reservation> lister(@Param("statut") StatutReservation statut, Pageable pageable);

    // Règle R1 : deux réservations actives se chevauchent si
    // arrivée1 < départ2 ET départ1 > arrivée2
    @Query("""
        SELECT COUNT(r) FROM Reservation r
        WHERE r.chambre.id = :chambreId
          AND r.statut IN :statuts
          AND r.dateArrivee < :depart
          AND r.dateDepart > :arrivee
        """)
    long compterChevauchements(@Param("chambreId") Long chambreId,
                               @Param("arrivee") LocalDate arrivee,
                               @Param("depart") LocalDate depart,
                               @Param("statuts") List<StatutReservation> statuts);

    @Query("""
        SELECT c FROM Chambre c JOIN FETCH c.typeChambre t
        WHERE c.statut <> :horsService
          AND t.capacite >= :personnes
          AND NOT EXISTS (
              SELECT r.id FROM Reservation r
              WHERE r.chambre = c
                AND r.statut IN :statuts
                AND r.dateArrivee < :depart
                AND r.dateDepart > :arrivee)
        ORDER BY c.numero
        """)
    List<Chambre> chambresDisponibles(@Param("arrivee") LocalDate arrivee,
                                      @Param("depart") LocalDate depart,
                                      @Param("personnes") int personnes,
                                      @Param("statuts") List<StatutReservation> statuts,
                                      @Param("horsService") StatutChambre horsService);
}