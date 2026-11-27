package com.inptic.hotel.controller;

import com.inptic.hotel.entity.Reservation;
import com.inptic.hotel.entity.StatutReservation;
import com.inptic.hotel.exception.RegleGestionException;
import com.inptic.hotel.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService service;

    @GetMapping
    public String liste(@RequestParam(required = false) StatutReservation statut,
                        @RequestParam(defaultValue = "0") int page,
                        Model model) {
        model.addAttribute("reservations", service.lister(statut, page, 8));
        model.addAttribute("statut", statut);
        model.addAttribute("statuts", StatutReservation.values());
        return "reservations/liste";
    }

    @GetMapping("/nouvelle")
    public String nouvelle(@RequestParam(required = false)
                           @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate arrivee,
                           @RequestParam(required = false)
                           @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate depart,
                           @RequestParam(defaultValue = "1") int personnes,
                           Model model) {
        model.addAttribute("arrivee", arrivee);
        model.addAttribute("depart", depart);
        model.addAttribute("personnes", personnes);
        model.addAttribute("clients", service.clients());

        if (arrivee != null || depart != null) {
            try {
                model.addAttribute("offres", service.rechercherOffres(arrivee, depart, personnes));
            } catch (RegleGestionException e) {
                model.addAttribute("erreur", e.getMessage());
            }
        }
        return "reservations/nouvelle";
    }

    @PostMapping
    public String creer(@RequestParam(required = false) Long clientId,
                        @RequestParam(required = false) Long chambreId,
                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate arrivee,
                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate depart,
                        @RequestParam int personnes,
                        RedirectAttributes ra) {
        try {
            Reservation r = service.creer(clientId, chambreId, arrivee, depart, personnes);
            ra.addFlashAttribute("succes", "Réservation n°" + r.getId() + " confirmée. Acompte à encaisser : "
                    + r.getAcompte().toPlainString() + " FCFA.");
            return "redirect:/reservations";
        } catch (RegleGestionException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/reservations/nouvelle?arrivee=" + arrivee
                    + "&depart=" + depart + "&personnes=" + personnes;
        }
    }

    @PostMapping("/{id}/annuler")
    public String annuler(@PathVariable Long id, RedirectAttributes ra) {
        try {
            service.annuler(id);
            ra.addFlashAttribute("succes", "Réservation annulée.");
        } catch (RegleGestionException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/reservations";
    }
}