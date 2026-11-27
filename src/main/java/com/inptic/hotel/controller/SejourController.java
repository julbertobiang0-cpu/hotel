package com.inptic.hotel.controller;

import com.inptic.hotel.entity.Facture;
import com.inptic.hotel.entity.Sejour;
import com.inptic.hotel.exception.RegleGestionException;
import com.inptic.hotel.service.SejourService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/sejours")
@RequiredArgsConstructor
public class SejourController {

    private final SejourService service;

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("sejours", service.lister());
        return "sejours/liste";
    }

    @GetMapping("/reservation/{reservationId}")
    public String parReservation(@PathVariable Long reservationId, RedirectAttributes ra) {
        try {
            return "redirect:/sejours/" + service.idParReservation(reservationId);
        } catch (RegleGestionException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/reservations";
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("sejour", service.trouver(id));
        model.addAttribute("consommations", service.consommations(id));
        model.addAttribute("totalServices", service.totalServices(id));
        model.addAttribute("services", service.servicesDisponibles());
        model.addAttribute("factureId", service.idFactureDuSejour(id));
        return "sejours/detail";
    }

    @PostMapping("/checkin/{reservationId}")
    public String checkIn(@PathVariable Long reservationId, RedirectAttributes ra) {
        try {
            Sejour s = service.checkIn(reservationId);
            ra.addFlashAttribute("succes", "Check-in effectué.");
            return "redirect:/sejours/" + s.getId();
        } catch (RegleGestionException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/reservations";
        }
    }

    @PostMapping("/{id}/services")
    public String ajouterService(@PathVariable Long id,
                                 @RequestParam(required = false) Long serviceId,
                                 @RequestParam(defaultValue = "1") int quantite,
                                 RedirectAttributes ra) {
        try {
            service.ajouterService(id, serviceId, quantite);
            ra.addFlashAttribute("succes", "Service ajouté au séjour.");
        } catch (RegleGestionException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/sejours/" + id;
    }

    @PostMapping("/{id}/checkout")
    public String checkOut(@PathVariable Long id, RedirectAttributes ra) {
        try {
            Facture f = service.checkOut(id);
            ra.addFlashAttribute("succes", "Check-out effectué. Facture générée.");
            return "redirect:/factures/" + f.getId();
        } catch (RegleGestionException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/sejours/" + id;
        }
    }
}