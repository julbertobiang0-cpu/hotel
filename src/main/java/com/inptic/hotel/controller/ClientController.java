package com.inptic.hotel.controller;

import com.inptic.hotel.entity.Client;
import com.inptic.hotel.service.ClientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;

    @GetMapping
    public String liste(@RequestParam(defaultValue = "") String q,
                        @RequestParam(defaultValue = "0") int page,
                        Model model) {
        Page<Client> clients = clientService.lister(q, page, 5);
        model.addAttribute("clients", clients);
        model.addAttribute("q", q);
        return "clients/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("client", new Client());
        return "clients/formulaire";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("client", clientService.trouver(id));
        return "clients/formulaire";
    }

    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("client") Client client,
                              BindingResult result,
                              RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "clients/formulaire";
        }
        clientService.enregistrer(client);
        ra.addFlashAttribute("succes", "Client enregistré avec succès.");
        return "redirect:/clients";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        try {
            clientService.supprimer(id);
            ra.addFlashAttribute("succes", "Client supprimé.");
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("erreur", "Impossible de supprimer : ce client a des réservations.");
        }
        return "redirect:/clients";
    }
}