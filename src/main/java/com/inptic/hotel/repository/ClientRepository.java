package com.inptic.hotel.repository;

import com.inptic.hotel.entity.Client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClientRepository extends JpaRepository<Client, Long> {

    @Query("""
        SELECT c FROM Client c
        WHERE LOWER(c.nom) LIKE LOWER(CONCAT('%', :q, '%'))
           OR LOWER(c.prenom) LIKE LOWER(CONCAT('%', :q, '%'))
           OR c.telephone LIKE CONCAT('%', :q, '%')
        """)
    Page<Client> rechercher(@Param("q") String q, Pageable pageable);
}