package com.inptic.hotel.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
public class GestionnaireErreurs {

    private static final Logger log = LoggerFactory.getLogger(GestionnaireErreurs.class);

    @ExceptionHandler({IllegalArgumentException.class, RegleGestionException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String introuvable(Exception e, Model model) {
        log.warn("Ressource ou règle de gestion : {}", e.getMessage());
        model.addAttribute("titre", "Élément introuvable");
        model.addAttribute("message", e.getMessage());
        return "erreur";
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String erreurInterne(Exception e, Model model) {
        log.error("Erreur inattendue", e);
        model.addAttribute("titre", "Une erreur est survenue");
        model.addAttribute("message", "Veuillez réessayer ou contacter l'administrateur.");
        return "erreur";
    }
}