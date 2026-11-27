package com.inptic.hotel.service;

import com.inptic.hotel.entity.TypeChambre;
import com.inptic.hotel.repository.TypeChambreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TypeChambreService {

    private final TypeChambreRepository repo;

    @Transactional(readOnly = true)
    public List<TypeChambre> lister() {
        return repo.findAll(Sort.by("libelle").ascending());
    }

    @Transactional(readOnly = true)
    public TypeChambre trouver(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Type de chambre introuvable : " + id));
    }

    @Transactional(readOnly = true)
    public boolean libelleDejaUtilise(TypeChambre t) {
        if (t.getLibelle() == null) {
            return false;
        }
        String libelle = t.getLibelle().trim();
        return t.getId() == null
                ? repo.existsByLibelleIgnoreCase(libelle)
                : repo.existsByLibelleIgnoreCaseAndIdNot(libelle, t.getId());
    }

    @Transactional
    public TypeChambre enregistrer(TypeChambre t) {
        return repo.save(t);
    }

    @Transactional
    public void supprimer(Long id) {
        repo.deleteById(id);
        repo.flush();
    }
}