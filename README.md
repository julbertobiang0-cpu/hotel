\# Gestion hôtelière (Spring Boot)



Application web de réservation et de gestion d'un hôtel : chambres, tarifs par saison,

réservations avec acompte de 30 %, check-in, check-out, services annexes, facturation,

tableau de bord et journal des actions.

Projet du module « Framework Java » (INPTIC, Licence 2 Génie Informatique), thème 18.



\## Prérequis

\- Java 17

\- MySQL / MariaDB (XAMPP)

\- Maven (le wrapper `mvnw` est inclus)



\## Installation

1\. Démarrer MySQL (XAMPP).

2\. Adapter si besoin le port, l'utilisateur et le mot de passe dans

&#x20;  `src/main/resources/application.properties` (port 3307 dans ma configuration).

3\. Base de données, au choix :

&#x20;  - laisser l'application créer la base `hotel\_db` et les tables au premier démarrage ;

&#x20;  - ou importer `sql/hotel\_db.sql` (créer d'abord une base vide `hotel\_db` dans phpMyAdmin).

4\. Lancer : `.\\mvnw.cmd spring-boot:run`

5\. Ouvrir http://localhost:8080



\## Comptes de test

| Rôle | Utilisateur | Mot de passe | Droits |

|---|---|---|---|

| Directeur | directeur | Directeur@2026 | Tout : tarifs, saisons, services, journal |

| Réceptionniste | reception | Reception@2026 | Clients, réservations, séjours, factures, tableau de bord |

| Gouvernante | gouvernante | Gouvernante@2026 | Chambres (mise à jour des statuts) |



Les mots de passe sont chiffrés avec BCrypt en base.



\## Fonctionnalités

\- Chambres, types de chambre, saisons tarifaires, services annexes (CRUD, recherche, pagination)

\- Recherche de disponibilité par dates et réservation avec acompte

\- Check-in, services consommés, check-out et facture imprimable

\- Tableau de bord (taux d'occupation, arrivées et départs du jour, chiffre d'affaires, impayés)

\- Journal des actions (qui, quoi, quand)

\- Sécurité : connexion par formulaire, 3 rôles



\## Règles de gestion

\- R1 : aucun chevauchement de réservation pour une même chambre

\- R2 : acompte de 30 % à la confirmation

\- R3 : tarif de haute saison appliqué automatiquement, nuit par nuit



\## Tests

`.\\mvnw.cmd test` (8 tests unitaires sur les services, JUnit 5 et Mockito)



\## Architecture

Packages : `config`, `controller`, `dto`, `entity`, `exception`, `repository`, `service`.

Vues Thymeleaf et Bootstrap dans `src/main/resources/templates`.



\## Auteur

Julbert BEYEME OBIANG, Licence 2 Génie Informatique, INPTIC.

