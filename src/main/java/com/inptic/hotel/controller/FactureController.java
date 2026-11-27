package com.inptic.hotel.controller;

import com.inptic.hotel.entity.Facture;
import com.inptic.hotel.exception.RegleGestionException;
import com.inptic.hotel.service.FactureService;
import com.inptic.hotel.service.SejourService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/factures")
@RequiredArgsConstructor
public class FactureController {

    private final FactureService factureService;
    private final SejourService sejourService;

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("factures", factureService.lister());
        return "factures/liste";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Facture f = factureService.trouver(id);
        model.addAttribute("facture", f);
        model.addAttribute("consommations", sejourService.consommations(f.getSejour().getId()));
        return "factures/detail";
    }

    @PostMapping("/{id}/encaisser")
    public String encaisser(@PathVariable Long id, RedirectAttributes ra) {
        try {
            factureService.encaisser(id);
            ra.addFlashAttribute("succes", "Paiement enregistré : facture payée.");
        } catch (RegleGestionException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/factures/" + id;
    }
}