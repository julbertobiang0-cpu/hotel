package com.inptic.hotel.controller;

import com.inptic.hotel.entity.Saison;
import com.inptic.hotel.service.SaisonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/saisons")
@RequiredArgsConstructor
public class SaisonController {

    private final SaisonService service;

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("saisons", service.lister());
        return "saisons/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("saison", new Saison());
        return "saisons/formulaire";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("saison", service.trouver(id));
        return "saisons/formulaire";
    }

    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("saison") Saison saison,
                              BindingResult result,
                              RedirectAttributes ra) {
        if (service.datesInvalides(saison)) {
            result.rejectValue("dateFin", "dates", "La date de fin doit être après la date de début");
        }
        if (result.hasErrors()) {
            return "saisons/formulaire";
        }
        service.enregistrer(saison);
        ra.addFlashAttribute("succes", "Saison enregistrée avec succès.");
        return "redirect:/saisons";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        service.supprimer(id);
        ra.addFlashAttribute("succes", "Saison supprimée.");
        return "redirect:/saisons";
    }
}