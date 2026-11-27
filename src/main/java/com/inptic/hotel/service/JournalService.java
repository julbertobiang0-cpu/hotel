package com.inptic.hotel.service;

import com.inptic.hotel.entity.JournalAction;
import com.inptic.hotel.repository.JournalActionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class JournalService {

    private final JournalActionRepository repo;

    // Transaction séparée : un problème de journal ne doit jamais bloquer une réservation
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void enregistrer(String action, String detail) {
        JournalAction j = new JournalAction();
        j.setDateAction(LocalDateTime.now());
        j.setUtilisateur(utilisateurCourant());
        j.setAction(action);
        j.setDetail(detail);
        repo.save(j);
    }

    @Transactional(readOnly = true)
    public Page<JournalAction> lister(int page, int taille) {
        return repo.findAllByOrderByDateActionDesc(PageRequest.of(Math.max(page, 0), taille));
    }

    private String utilisateurCourant() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return "système";
        }
        return auth.getName();
    }
}