package com.inptic.hotel.repository;

import com.inptic.hotel.entity.ServiceConsomme;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceConsommeRepository extends JpaRepository<ServiceConsomme, Long> {

    @EntityGraph(attributePaths = "service")
    List<ServiceConsomme> findBySejourIdOrderByDateConsoAsc(Long sejourId);
}