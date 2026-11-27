package com.inptic.hotel.controller;

import com.inptic.hotel.service.JournalService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class JournalController {

    private final JournalService service;

    @GetMapping("/journal")
    public String afficher(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("journal", service.lister(page, 15));
        return "journal";
    }
}