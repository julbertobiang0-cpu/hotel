package com.inptic.hotel.repository;

import com.inptic.hotel.entity.Chambre;
import com.inptic.hotel.entity.StatutChambre;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ChambreRepository extends JpaRepository<Chambre, Long> {

    @EntityGraph(attributePaths = "typeChambre")
    @Query("""
        SELECT c FROM Chambre c
        WHERE (LOWER(c.numero) LIKE LOWER(CONCAT('%', :q, '%'))
            OR LOWER(c.typeChambre.libelle) LIKE LOWER(CONCAT('%', :q, '%')))
          AND (:statut IS NULL OR c.statut = :statut)
        """)
    Page<Chambre> rechercher(@Param("q") String q,
                             @Param("statut") StatutChambre statut,
                             Pageable pageable);

    @EntityGraph(attributePaths = "typeChambre")
    Optional<Chambre> findWithTypeChambreById(Long id);

    boolean existsByNumeroIgnoreCase(String numero);

    boolean existsByNumeroIgnoreCaseAndIdNot(String numero, Long id);
}