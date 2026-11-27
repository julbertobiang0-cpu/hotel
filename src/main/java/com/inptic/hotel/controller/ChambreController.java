package com.inptic.hotel.controller;

import com.inptic.hotel.entity.Chambre;
import com.inptic.hotel.entity.StatutChambre;
import com.inptic.hotel.entity.TypeChambre;
import com.inptic.hotel.service.ChambreService;
import com.inptic.hotel.service.TypeChambreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/chambres")
@RequiredArgsConstructor
public class ChambreController {

    private final ChambreService chambreService;
    private final TypeChambreService typeService;

    @ModelAttribute("types")
    public List<TypeChambre> types() {
        return typeService.lister();
    }

    @ModelAttribute("statuts")
    public StatutChambre[] statuts() {
        return StatutChambre.values();
    }

    @GetMapping
    public String liste(@RequestParam(defaultValue = "") String q,
                        @RequestParam(required = false) StatutChambre statut,
                        @RequestParam(defaultValue = "0") int page,
                        Model model) {
        Page<Chambre> chambres = chambreService.lister(q, statut, page, 5);
        model.addAttribute("chambres", chambres);
        model.addAttribute("q", q);
        model.addAttribute("statut", statut);
        return "chambres/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        Chambre chambre = new Chambre();
        chambre.setTypeChambre(new TypeChambre());
        model.addAttribute("chambre", chambre);
        return "chambres/formulaire";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("chambre", chambreService.trouver(id));
        return "chambres/formulaire";
    }

    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("chambre") Chambre chambre,
                              BindingResult result,
                              RedirectAttributes ra) {
        if (chambre.getTypeChambre() == null || chambre.getTypeChambre().getId() == null) {
            result.rejectValue("typeChambre", "requis", "Le type de chambre est obligatoire");
        }
        if (chambreService.numeroDejaUtilise(chambre)) {
            result.rejectValue("numero", "doublon", "Ce numéro de chambre existe déjà");
        }
        if (result.hasErrors()) {
            return "chambres/formulaire";
        }
        chambreService.enregistrer(chambre);
        ra.addFlashAttribute("succes", "Chambre enregistrée avec succès.");
        return "redirect:/chambres";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        try {
            chambreService.supprimer(id);
            ra.addFlashAttribute("succes", "Chambre supprimée.");
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("erreur", "Impossible de supprimer : cette chambre a des réservations.");
        }
        return "redirect:/chambres";
    }
}