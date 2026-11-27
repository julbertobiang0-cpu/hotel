package com.inptic.hotel.controller;

import com.inptic.hotel.service.TableauDeBordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class TableauDeBordController {

    private final TableauDeBordService service;

    @GetMapping("/tableau-de-bord")
    public String afficher(Model model) {
        model.addAttribute("ind", service.calculer());
        return "tableau-de-bord";
    }
}