package com.inptic.hotel.repository;

import com.inptic.hotel.entity.Facture;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FactureRepository extends JpaRepository<Facture, Long> {

    @EntityGraph(attributePaths = {"sejour", "sejour.reservation", "sejour.reservation.client",
            "sejour.reservation.chambre", "sejour.reservation.chambre.typeChambre"})
    Optional<Facture> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"sejour", "sejour.reservation", "sejour.reservation.client",
            "sejour.reservation.chambre"})
    List<Facture> findAllByOrderByDateEmissionDesc();

    Optional<Facture> findBySejourId(Long sejourId);
}