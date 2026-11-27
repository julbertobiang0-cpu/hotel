package com.inptic.hotel.controller;

import com.inptic.hotel.entity.TypeChambre;
import com.inptic.hotel.service.TypeChambreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/types-chambre")
@RequiredArgsConstructor
public class TypeChambreController {

    private final TypeChambreService service;

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("types", service.lister());
        return "types/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("typeChambre", new TypeChambre());
        return "types/formulaire";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("typeChambre", service.trouver(id));
        return "types/formulaire";
    }

    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("typeChambre") TypeChambre typeChambre,
                              BindingResult result,
                              RedirectAttributes ra) {
        if (service.libelleDejaUtilise(typeChambre)) {
            result.rejectValue("libelle", "doublon", "Ce libellé existe déjà");
        }
        if (result.hasErrors()) {
            return "types/formulaire";
        }
        service.enregistrer(typeChambre);
        ra.addFlashAttribute("succes", "Type de chambre enregistré avec succès.");
        return "redirect:/types-chambre";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        try {
            service.supprimer(id);
            ra.addFlashAttribute("succes", "Type de chambre supprimé.");
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("erreur", "Impossible de supprimer : des chambres utilisent ce type.");
        }
        return "redirect:/types-chambre";
    }
}