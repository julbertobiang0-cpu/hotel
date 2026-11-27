package com.inptic.hotel.repository;

import com.inptic.hotel.entity.TypeChambre;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TypeChambreRepository extends JpaRepository<TypeChambre, Long> {

    boolean existsByLibelleIgnoreCase(String libelle);

    boolean existsByLibelleIgnoreCaseAndIdNot(String libelle, Long id);
}