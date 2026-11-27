package com.inptic.hotel.service;

import com.inptic.hotel.entity.Facture;
import com.inptic.hotel.entity.StatutFacture;
import com.inptic.hotel.exception.RegleGestionException;
import com.inptic.hotel.repository.FactureRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FactureService {

    private final FactureRepository repo;

    @Transactional(readOnly = true)
    public List<Facture> lister() {
        return repo.findAllByOrderByDateEmissionDesc();
    }

    @Transactional(readOnly = true)
    public Facture trouver(Long id) {
        return repo.findWithDetailsById(id)
                .orElseThrow(() -> new RegleGestionException("Facture introuvable."));
    }

    @Transactional
    public void encaisser(Long id) {
        Facture f = repo.findById(id)
                .orElseThrow(() -> new RegleGestionException("Facture introuvable."));
        if (f.getStatut() == StatutFacture.PAYEE) {
            throw new RegleGestionException("Cette facture est déjà payée.");
        }
        f.setStatut(StatutFacture.PAYEE);
    }
}