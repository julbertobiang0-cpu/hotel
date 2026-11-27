package com.inptic.hotel.service;

import com.inptic.hotel.entity.Saison;
import com.inptic.hotel.repository.SaisonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SaisonService {

    private final SaisonRepository repo;

    @Transactional(readOnly = true)
    public List<Saison> lister() {
        return repo.findAll(Sort.by("dateDebut").descending());
    }

    @Transactional(readOnly = true)
    public Saison trouver(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Saison introuvable : " + id));
    }

    public boolean datesInvalides(Saison s) {
        return s.getDateDebut() != null && s.getDateFin() != null
                && s.getDateFin().isBefore(s.getDateDebut());
    }

    @Transactional
    public Saison enregistrer(Saison s) {
        return repo.save(s);
    }

    @Transactional
    public void supprimer(Long id) {
        repo.deleteById(id);
    }
}