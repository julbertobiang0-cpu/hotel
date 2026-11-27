package com.inptic.hotel.config;

import com.inptic.hotel.entity.RoleUtilisateur;
import com.inptic.hotel.entity.ServiceAnnexe;
import com.inptic.hotel.entity.Utilisateur;
import com.inptic.hotel.repository.ServiceAnnexeRepository;
import com.inptic.hotel.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final ServiceAnnexeRepository serviceRepo;
    private final UtilisateurRepository utilisateurRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (serviceRepo.count() == 0) {
            creerService("Petit-déjeuner", "3000");
            creerService("Repas au restaurant", "8000");
            creerService("Blanchisserie (par article)", "2000");
            creerService("Boisson au bar", "1500");
        }
        // Comptes de démonstration (à lister dans le README)
        if (utilisateurRepo.count() == 0) {
            creerUtilisateur("directeur", "Directeur@2026", "Directeur de l'hôtel", RoleUtilisateur.DIRECTEUR);
            creerUtilisateur("reception", "Reception@2026", "Réceptionniste", RoleUtilisateur.RECEPTIONNISTE);
            creerUtilisateur("gouvernante", "Gouvernante@2026", "Gouvernante", RoleUtilisateur.GOUVERNANTE);
        }
    }

    private void creerService(String libelle, String prix) {
        ServiceAnnexe s = new ServiceAnnexe();
        s.setLibelle(libelle);
        s.setPrix(new BigDecimal(prix));
        serviceRepo.save(s);
    }

    private void creerUtilisateur(String nom, String motDePasse, String nomComplet, RoleUtilisateur role) {
        Utilisateur u = new Utilisateur();
        u.setNomUtilisateur(nom);
        u.setMotDePasse(passwordEncoder.encode(motDePasse));
        u.setNomComplet(nomComplet);
        u.setRole(role);
        u.setActif(true);
        utilisateurRepo.save(u);
    }
}