package com.inptic.hotel.controller;

import com.inptic.hotel.entity.ServiceAnnexe;
import com.inptic.hotel.service.ServiceAnnexeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/services")
@RequiredArgsConstructor
public class ServiceAnnexeController {

    private final ServiceAnnexeService service;

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("services", service.lister());
        model.addAttribute("serviceAnnexe", new ServiceAnnexe());
        return "services/liste";
    }

    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("serviceAnnexe") ServiceAnnexe serviceAnnexe,
                              BindingResult result,
                              Model model,
                              RedirectAttributes ra) {
        if (service.libelleDejaUtilise(serviceAnnexe)) {
            result.rejectValue("libelle", "doublon", "Ce service existe déjà");
        }
        if (result.hasErrors()) {
            model.addAttribute("services", service.lister());
            return "services/liste";
        }
        service.enregistrer(serviceAnnexe);
        ra.addFlashAttribute("succes", "Service ajouté.");
        return "redirect:/services";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        try {
            service.supprimer(id);
            ra.addFlashAttribute("succes", "Service supprimé.");
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("erreur", "Impossible de supprimer : ce service a déjà été consommé.");
        }
        return "redirect:/services";
    }
}