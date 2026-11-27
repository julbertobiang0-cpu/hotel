package com.inptic.hotel.service;

import com.inptic.hotel.entity.Chambre;
import com.inptic.hotel.entity.StatutChambre;
import com.inptic.hotel.repository.ChambreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ChambreService {

    private final ChambreRepository repo;

    @Transactional(readOnly = true)
    public Page<Chambre> lister(String q, StatutChambre statut, int page, int taille) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), taille, Sort.by("numero").ascending());
        return repo.rechercher(q == null ? "" : q.trim(), statut, pageable);
    }

    @Transactional(readOnly = true)
    public Chambre trouver(Long id) {
        return repo.findWithTypeChambreById(id)
                .orElseThrow(() -> new IllegalArgumentException("Chambre introuvable : " + id));
    }

    @Transactional(readOnly = true)
    public boolean numeroDejaUtilise(Chambre c) {
        if (c.getNumero() == null) {
            return false;
        }
        String numero = c.getNumero().trim();
        return c.getId() == null
                ? repo.existsByNumeroIgnoreCase(numero)
                : repo.existsByNumeroIgnoreCaseAndIdNot(numero, c.getId());
    }

    @Transactional
    public Chambre enregistrer(Chambre c) {
        return repo.save(c);
    }

    @Transactional
    public void supprimer(Long id) {
        repo.deleteById(id);
        repo.flush();
    }
}