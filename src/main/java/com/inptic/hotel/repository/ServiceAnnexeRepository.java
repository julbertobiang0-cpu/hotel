package com.inptic.hotel.repository;

import com.inptic.hotel.entity.ServiceAnnexe;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceAnnexeRepository extends JpaRepository<ServiceAnnexe, Long> {

    boolean existsByLibelleIgnoreCase(String libelle);

    boolean existsByLibelleIgnoreCaseAndIdNot(String libelle, Long id);
}