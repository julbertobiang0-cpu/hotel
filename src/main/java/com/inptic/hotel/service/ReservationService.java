package com.inptic.hotel.service;

import com.inptic.hotel.dto.OffreChambre;
import com.inptic.hotel.entity.*;
import com.inptic.hotel.exception.RegleGestionException;
import com.inptic.hotel.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationService {

    // Règle R2 : acompte de 30 % à la confirmation
    private static final BigDecimal TAUX_ACOMPTE = new BigDecimal("0.30");

    private static final List<StatutReservation> STATUTS_ACTIFS =
            List.of(StatutReservation.CONFIRMEE, StatutReservation.EN_COURS);

    private final ReservationRepository reservationRepo;
    private final ChambreRepository chambreRepo;
    private final ClientRepository clientRepo;
    private final SaisonRepository saisonRepo;

    @Transactional(readOnly = true)
    public Page<Reservation> lister(StatutReservation statut, int page, int taille) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), taille, Sort.by("dateArrivee").descending());
        return reservationRepo.lister(statut, pageable);
    }

    @Transactional(readOnly = true)
    public List<Client> clients() {
        return clientRepo.findAll(Sort.by("nom").ascending());
    }

    @Transactional(readOnly = true)
    public List<OffreChambre> rechercherOffres(LocalDate arrivee, LocalDate depart, int personnes) {
        verifierDates(arrivee, depart);
        List<Saison> saisons = saisonRepo.findAll();
        return reservationRepo
                .chambresDisponibles(arrivee, depart, personnes, STATUTS_ACTIFS, StatutChambre.HORS_SERVICE)
                .stream()
                .map(c -> {
                    BigDecimal montant = calculerMontant(c, arrivee, depart, saisons);
                    return new OffreChambre(c, montant, calculerAcompte(montant));
                })
                .toList();
    }

    @Transactional
    public Reservation creer(Long clientId, Long chambreId, LocalDate arrivee,
                             LocalDate depart, int personnes) {
        if (clientId == null) {
            throw new RegleGestionException("Veuillez choisir un client.");
        }
        if (chambreId == null) {
            throw new RegleGestionException("Veuillez choisir une chambre.");
        }
        verifierDates(arrivee, depart);

        Client client = clientRepo.findById(clientId)
                .orElseThrow(() -> new RegleGestionException("Client introuvable."));
        Chambre chambre = chambreRepo.findWithTypeChambreById(chambreId)
                .orElseThrow(() -> new RegleGestionException("Chambre introuvable."));

        if (chambre.getStatut() == StatutChambre.HORS_SERVICE) {
            throw new RegleGestionException("Cette chambre est hors service.");
        }
        int capacite = chambre.getTypeChambre().getCapacite();
        if (personnes < 1 || personnes > capacite) {
            throw new RegleGestionException("Cette chambre accueille au maximum " + capacite + " personne(s).");
        }
        // R1 : aucun chevauchement pour une même chambre
        if (reservationRepo.compterChevauchements(chambreId, arrivee, depart, STATUTS_ACTIFS) > 0) {
            throw new RegleGestionException("Cette chambre est déjà réservée sur tout ou partie de cette période.");
        }

        BigDecimal total = calculerMontant(chambre, arrivee, depart, saisonRepo.findAll());

        Reservation r = new Reservation();
        r.setClient(client);
        r.setChambre(chambre);
        r.setDateArrivee(arrivee);
        r.setDateDepart(depart);
        r.setNbPersonnes(personnes);
        r.setMontantTotal(total);
        r.setAcompte(calculerAcompte(total));
        r.setStatut(StatutReservation.CONFIRMEE);
        return reservationRepo.save(r);
    }

    @Transactional
    public void annuler(Long id) {
        Reservation r = reservationRepo.findById(id)
                .orElseThrow(() -> new RegleGestionException("Réservation introuvable."));
        if (r.getStatut() != StatutReservation.CONFIRMEE) {
            throw new RegleGestionException("Seule une réservation confirmée peut être annulée.");
        }
        r.setStatut(StatutReservation.ANNULEE);
        reservationRepo.save(r);
    }

    // ---------- Règles de calcul ----------

    private void verifierDates(LocalDate arrivee, LocalDate depart) {
        if (arrivee == null || depart == null) {
            throw new RegleGestionException("Les dates d'arrivée et de départ sont obligatoires.");
        }
        if (!depart.isAfter(arrivee)) {
            throw new RegleGestionException("La date de départ doit être après la date d'arrivée.");
        }
        if (arrivee.isBefore(LocalDate.now())) {
            throw new RegleGestionException("La date d'arrivée ne peut pas être dans le passé.");
        }
    }

    // R3 : le tarif de saison est appliqué automatiquement, nuit par nuit
    private BigDecimal calculerMontant(Chambre chambre, LocalDate arrivee, LocalDate depart,
                                       List<Saison> saisons) {
        BigDecimal prixBase = chambre.getTypeChambre().getPrixBase();
        BigDecimal total = BigDecimal.ZERO;
        for (LocalDate nuit = arrivee; nuit.isBefore(depart); nuit = nuit.plusDays(1)) {
            total = total.add(prixBase.multiply(coefficientPour(nuit, saisons)));
        }
        return total.setScale(0, RoundingMode.HALF_UP);
    }

    // Si plusieurs saisons couvrent la même nuit, on retient le coefficient le plus élevé
    private BigDecimal coefficientPour(LocalDate nuit, List<Saison> saisons) {
        BigDecimal coeff = BigDecimal.ONE;
        for (Saison s : saisons) {
            if (!nuit.isBefore(s.getDateDebut()) && !nuit.isAfter(s.getDateFin())) {
                coeff = coeff.max(s.getCoefficient());
            }
        }
        return coeff;
    }

    private BigDecimal calculerAcompte(BigDecimal total) {
        return total.multiply(TAUX_ACOMPTE).setScale(0, RoundingMode.HALF_UP);
    }
}