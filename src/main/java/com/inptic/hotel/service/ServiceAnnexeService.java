package com.inptic.hotel.service;

import com.inptic.hotel.entity.ServiceAnnexe;
import com.inptic.hotel.repository.ServiceAnnexeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ServiceAnnexeService {

    private final ServiceAnnexeRepository repo;

    @Transactional(readOnly = true)
    public List<ServiceAnnexe> lister() {
        return repo.findAll(Sort.by("libelle").ascending());
    }

    @Transactional(readOnly = true)
    public boolean libelleDejaUtilise(ServiceAnnexe s) {
        if (s.getLibelle() == null) {
            return false;
        }
        String libelle = s.getLibelle().trim();
        return s.getId() == null
                ? repo.existsByLibelleIgnoreCase(libelle)
                : repo.existsByLibelleIgnoreCaseAndIdNot(libelle, s.getId());
    }

    @Transactional
    public ServiceAnnexe enregistrer(ServiceAnnexe s) {
        s.setLibelle(s.getLibelle().trim());
        return repo.save(s);
    }

    @Transactional
    public void supprimer(Long id) {
        repo.deleteById(id);
        repo.flush();
    }
}