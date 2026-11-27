package com.inptic.hotel.service;

import com.inptic.hotel.entity.*;
import com.inptic.hotel.exception.RegleGestionException;
import com.inptic.hotel.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SejourService {

    private final SejourRepository sejourRepo;
    private final ReservationRepository reservationRepo;
    private final ServiceAnnexeRepository serviceRepo;
    private final ServiceConsommeRepository consoRepo;
    private final FactureRepository factureRepo;

    // ---------- Consultation ----------

    @Transactional(readOnly = true)
    public List<Sejour> lister() {
        return sejourRepo.findAllByOrderByDateCheckInDesc();
    }

    @Transactional(readOnly = true)
    public Sejour trouver(Long id) {
        return sejourRepo.findWithDetailsById(id)
                .orElseThrow(() -> new RegleGestionException("Séjour introuvable."));
    }

    @Transactional(readOnly = true)
    public Long idParReservation(Long reservationId) {
        return sejourRepo.findByReservationId(reservationId)
                .map(Sejour::getId)
                .orElseThrow(() -> new RegleGestionException(
                        "Aucun séjour pour cette réservation : le check-in n'a pas été effectué."));
    }

    @Transactional(readOnly = true)
    public List<ServiceConsomme> consommations(Long sejourId) {
        return consoRepo.findBySejourIdOrderByDateConsoAsc(sejourId);
    }

    @Transactional(readOnly = true)
    public List<ServiceAnnexe> servicesDisponibles() {
        return serviceRepo.findAll(org.springframework.data.domain.Sort.by("libelle").ascending());
    }

    @Transactional(readOnly = true)
    public BigDecimal totalServices(Long sejourId) {
        return consoRepo.findBySejourIdOrderByDateConsoAsc(sejourId).stream()
                .map(ServiceConsomme::getTotalLigne)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional(readOnly = true)
    public Long idFactureDuSejour(Long sejourId) {
        return factureRepo.findBySejourId(sejourId).map(Facture::getId).orElse(null);
    }

    // ---------- Check-in ----------

    @Transactional
    public Sejour checkIn(Long reservationId) {
        Reservation r = reservationRepo.findById(reservationId)
                .orElseThrow(() -> new RegleGestionException("Réservation introuvable."));

        if (r.getStatut() != StatutReservation.CONFIRMEE) {
            throw new RegleGestionException("Seule une réservation confirmée peut faire l'objet d'un check-in.");
        }
        if (LocalDate.now().isBefore(r.getDateArrivee())) {
            throw new RegleGestionException("Le check-in n'est possible qu'à partir de la date d'arrivée ("
                    + r.getDateArrivee().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + ").");
        }
        Chambre chambre = r.getChambre();
        if (chambre.getStatut() != StatutChambre.LIBRE) {
            throw new RegleGestionException("La chambre " + chambre.getNumero()
                    + " n'est pas libre (statut : " + chambre.getStatut()
                    + "). Mettez son statut à jour dans le menu Chambres.");
        }

        Sejour s = new Sejour();
        s.setReservation(r);
        s.setDateCheckIn(LocalDateTime.now());

        r.setStatut(StatutReservation.EN_COURS);
        chambre.setStatut(StatutChambre.OCCUPEE);
        return sejourRepo.save(s);
    }

    // ---------- Services annexes ----------

    @Transactional
    public void ajouterService(Long sejourId, Long serviceId, int quantite) {
        Sejour s = sejourRepo.findById(sejourId)
                .orElseThrow(() -> new RegleGestionException("Séjour introuvable."));
        if (s.getDateCheckOut() != null) {
            throw new RegleGestionException("Ce séjour est terminé : impossible d'ajouter un service.");
        }
        if (serviceId == null) {
            throw new RegleGestionException("Veuillez choisir un service.");
        }
        if (quantite < 1) {
            throw new RegleGestionException("La quantité doit être d'au moins 1.");
        }
        ServiceAnnexe svc = serviceRepo.findById(serviceId)
                .orElseThrow(() -> new RegleGestionException("Service introuvable."));

        ServiceConsomme c = new ServiceConsomme();
        c.setSejour(s);
        c.setService(svc);
        c.setQuantite(quantite);
        c.setPrixUnitaire(svc.getPrix());
        c.setDateConso(LocalDateTime.now());
        consoRepo.save(c);
    }

    // ---------- Check-out et facturation ----------

    @Transactional
    public Facture checkOut(Long sejourId) {
        Sejour s = sejourRepo.findById(sejourId)
                .orElseThrow(() -> new RegleGestionException("Séjour introuvable."));
        if (s.getDateCheckOut() != null) {
            throw new RegleGestionException("Le check-out a déjà été effectué pour ce séjour.");
        }

        LocalDateTime maintenant = LocalDateTime.now();
        Reservation r = s.getReservation();

        s.setDateCheckOut(maintenant);
        r.setStatut(StatutReservation.TERMINEE);
        r.getChambre().setStatut(StatutChambre.A_NETTOYER);

        BigDecimal hebergement = r.getMontantTotal();
        BigDecimal services = totalServices(sejourId);
        BigDecimal total = hebergement.add(services);
        BigDecimal acompte = r.getAcompte() == null ? BigDecimal.ZERO : r.getAcompte();

        Facture f = new Facture();
        f.setSejour(s);
        f.setNumero(String.format("FAC-%d-%04d", maintenant.getYear(), factureRepo.count() + 1));
        f.setDateEmission(maintenant);
        f.setMontantHebergement(hebergement);
        f.setMontantServices(services);
        f.setTotal(total);
        f.setAcompteVerse(acompte);
        f.setResteAPayer(total.subtract(acompte));
        f.setStatut(StatutFacture.EMISE);
        return factureRepo.save(f);
    }
}