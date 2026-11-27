package com.inptic.hotel.repository;

import com.inptic.hotel.entity.Sejour;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SejourRepository extends JpaRepository<Sejour, Long> {

    @EntityGraph(attributePaths = {"reservation", "reservation.client",
            "reservation.chambre", "reservation.chambre.typeChambre"})
    Optional<Sejour> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"reservation", "reservation.client", "reservation.chambre"})
    List<Sejour> findAllByOrderByDateCheckInDesc();

    Optional<Sejour> findByReservationId(Long reservationId);
}