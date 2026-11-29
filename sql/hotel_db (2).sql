-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Hôte : 127.0.0.1:3307
-- Généré le : lun. 30 nov. 2026 à 00:39
-- Version du serveur : 10.4.32-MariaDB
-- Version de PHP : 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de données : `hotel_db`
--

-- --------------------------------------------------------

--
-- Structure de la table `chambre`
--

CREATE TABLE `chambre` (
  `id` bigint(20) NOT NULL,
  `etage` int(11) NOT NULL,
  `numero` varchar(255) NOT NULL,
  `statut` enum('A_NETTOYER','HORS_SERVICE','LIBRE','OCCUPEE') NOT NULL,
  `type_chambre_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `chambre`
--

INSERT INTO `chambre` (`id`, `etage`, `numero`, `statut`, `type_chambre_id`) VALUES
(1, 1, '101', 'A_NETTOYER', 1),
(2, 0, '102', 'A_NETTOYER', 1),
(3, 3, '103', 'LIBRE', 1),
(4, 3, '104', 'LIBRE', 1),
(5, 3, '105', 'A_NETTOYER', 1);

-- --------------------------------------------------------

--
-- Structure de la table `client`
--

CREATE TABLE `client` (
  `id` bigint(20) NOT NULL,
  `email` varchar(255) DEFAULT NULL,
  `nom` varchar(255) NOT NULL,
  `piece_identite` varchar(255) DEFAULT NULL,
  `prenom` varchar(255) NOT NULL,
  `telephone` varchar(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `client`
--

INSERT INTO `client` (`id`, `email`, `nom`, `piece_identite`, `prenom`, `telephone`) VALUES
(1, 'julbertobiang0@gmail.com', 'BEYEME', '1234567', 'Habib', '066596760'),
(2, 'Raoulboko0@gmail.com', 'AMOUSSOU', '1002947', 'Raoul', '077827059'),
(3, 'obiangwarel0@gmail.com', 'Obiang', '123456809', 'warel', '077565434'),
(4, 'hakimbance@gmail.com', 'Bance', '1234567890', 'Hakim', '074022735');

-- --------------------------------------------------------

--
-- Structure de la table `facture`
--

CREATE TABLE `facture` (
  `id` bigint(20) NOT NULL,
  `acompte_verse` decimal(38,2) NOT NULL,
  `date_emission` datetime(6) NOT NULL,
  `montant_hebergement` decimal(38,2) NOT NULL,
  `montant_services` decimal(38,2) NOT NULL,
  `numero` varchar(255) NOT NULL,
  `reste_a_payer` decimal(38,2) NOT NULL,
  `statut` enum('EMISE','PAYEE') NOT NULL,
  `total` decimal(38,2) NOT NULL,
  `sejour_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `facture`
--

INSERT INTO `facture` (`id`, `acompte_verse`, `date_emission`, `montant_hebergement`, `montant_services`, `numero`, `reste_a_payer`, `statut`, `total`, `sejour_id`) VALUES
(1, 332250.00, '2026-11-27 01:12:43.000000', 1107500.00, 8000.00, 'FAC-2026-0001', 783250.00, 'PAYEE', 1115500.00, 1),
(2, 322500.00, '2026-11-27 16:15:58.000000', 1075000.00, 14000.00, 'FAC-2026-0002', 766500.00, 'PAYEE', 1089000.00, 2),
(3, 22500.00, '2026-11-27 23:15:07.000000', 75000.00, 3000.00, 'FAC-2026-0003', 55500.00, 'PAYEE', 78000.00, 3);

-- --------------------------------------------------------

--
-- Structure de la table `journal_action`
--

CREATE TABLE `journal_action` (
  `id` bigint(20) NOT NULL,
  `action` varchar(255) NOT NULL,
  `date_action` datetime(6) NOT NULL,
  `detail` varchar(500) DEFAULT NULL,
  `utilisateur` varchar(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `journal_action`
--

INSERT INTO `journal_action` (`id`, `action`, `date_action`, `detail`, `utilisateur`) VALUES
(1, 'RESERVATION_CREEE', '2026-11-27 23:14:18.000000', 'Réservation n°4 du 2026-11-28 au 2026-11-30', 'reception'),
(2, 'CHECK_IN', '2026-11-27 23:14:39.000000', 'Séjour n°3', 'reception'),
(3, 'SERVICE_AJOUTE', '2026-11-27 23:14:58.000000', 'Séjour n°3, service n°1, quantité 1', 'reception'),
(4, 'CHECK_OUT', '2026-11-27 23:15:07.000000', 'Facture FAC-2026-0003, total 78000.00 FCFA', 'reception'),
(5, 'FACTURE_PAYEE', '2026-11-27 23:15:12.000000', 'Facture n°3', 'reception'),
(6, 'RESERVATION_ANNULEE', '2026-11-27 23:19:48.000000', 'Réservation n°1', 'directeur');

-- --------------------------------------------------------

--
-- Structure de la table `reservation`
--

CREATE TABLE `reservation` (
  `id` bigint(20) NOT NULL,
  `acompte` decimal(38,2) DEFAULT NULL,
  `date_arrivee` date NOT NULL,
  `date_creation` datetime(6) DEFAULT NULL,
  `date_depart` date NOT NULL,
  `montant_total` decimal(38,2) DEFAULT NULL,
  `nb_personnes` int(11) DEFAULT NULL,
  `statut` enum('ANNULEE','CONFIRMEE','EN_COURS','TERMINEE') NOT NULL,
  `chambre_id` bigint(20) NOT NULL,
  `client_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `reservation`
--

INSERT INTO `reservation` (`id`, `acompte`, `date_arrivee`, `date_creation`, `date_depart`, `montant_total`, `nb_personnes`, `statut`, `chambre_id`, `client_id`) VALUES
(1, 2852250.00, '2026-12-12', '2026-11-26 20:25:31.000000', '2027-12-12', 9507500.00, 1, 'ANNULEE', 3, 3),
(2, 332250.00, '2026-11-27', '2026-11-27 01:07:58.000000', '2027-01-01', 1107500.00, 2, 'TERMINEE', 1, 2),
(3, 322500.00, '2026-11-27', '2026-11-27 16:15:27.000000', '2026-12-31', 1075000.00, 2, 'TERMINEE', 2, 1),
(4, 22500.00, '2026-11-28', '2026-11-27 23:14:18.000000', '2026-11-30', 75000.00, 2, 'TERMINEE', 5, 4);

-- --------------------------------------------------------

--
-- Structure de la table `saison`
--

CREATE TABLE `saison` (
  `id` bigint(20) NOT NULL,
  `coefficient` decimal(38,2) NOT NULL,
  `date_debut` date NOT NULL,
  `date_fin` date NOT NULL,
  `nom` varchar(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `saison`
--

INSERT INTO `saison` (`id`, `coefficient`, `date_debut`, `date_fin`, `nom`) VALUES
(1, 1.30, '2026-12-01', '2027-12-31', 'Moyen Saison 2026'),
(2, 1.50, '2026-11-27', '2027-12-31', 'Haute Saison 2026');

-- --------------------------------------------------------

--
-- Structure de la table `sejour`
--

CREATE TABLE `sejour` (
  `id` bigint(20) NOT NULL,
  `date_check_in` datetime(6) NOT NULL,
  `date_check_out` datetime(6) DEFAULT NULL,
  `reservation_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `sejour`
--

INSERT INTO `sejour` (`id`, `date_check_in`, `date_check_out`, `reservation_id`) VALUES
(1, '2026-11-27 01:11:02.000000', '2026-11-27 01:12:43.000000', 2),
(2, '2026-11-27 16:15:33.000000', '2026-11-27 16:15:58.000000', 3),
(3, '2026-11-27 23:14:39.000000', '2026-11-27 23:15:07.000000', 4);

-- --------------------------------------------------------

--
-- Structure de la table `service_annexe`
--

CREATE TABLE `service_annexe` (
  `id` bigint(20) NOT NULL,
  `libelle` varchar(255) NOT NULL,
  `prix` decimal(38,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `service_annexe`
--

INSERT INTO `service_annexe` (`id`, `libelle`, `prix`) VALUES
(1, 'Petit-déjeuner', 3000.00),
(2, 'Repas au restaurant', 8000.00),
(3, 'Blanchisserie (par article)', 2000.00),
(4, 'Boisson au bar', 1500.00),
(5, 'Boisson', 5000.00),
(6, 'Gambas', 15000.00);

-- --------------------------------------------------------

--
-- Structure de la table `service_consomme`
--

CREATE TABLE `service_consomme` (
  `id` bigint(20) NOT NULL,
  `date_conso` datetime(6) DEFAULT NULL,
  `prix_unitaire` decimal(38,2) NOT NULL,
  `quantite` int(11) NOT NULL,
  `sejour_id` bigint(20) NOT NULL,
  `service_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `service_consomme`
--

INSERT INTO `service_consomme` (`id`, `date_conso`, `prix_unitaire`, `quantite`, `sejour_id`, `service_id`) VALUES
(1, '2026-11-27 01:12:10.000000', 3000.00, 2, 1, 1),
(2, '2026-11-27 01:12:22.000000', 2000.00, 1, 1, 3),
(3, '2026-11-27 16:15:41.000000', 8000.00, 1, 2, 2),
(4, '2026-11-27 16:15:53.000000', 3000.00, 2, 2, 1),
(5, '2026-11-27 23:14:57.000000', 3000.00, 1, 3, 1);

-- --------------------------------------------------------

--
-- Structure de la table `type_chambre`
--

CREATE TABLE `type_chambre` (
  `id` bigint(20) NOT NULL,
  `capacite` int(11) NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  `libelle` varchar(255) NOT NULL,
  `prix_base` decimal(38,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `type_chambre`
--

INSERT INTO `type_chambre` (`id`, `capacite`, `description`, `libelle`, `prix_base`) VALUES
(1, 2, 'PROPRE', 'Standard', 25000.00),
(2, 5, 'Au chaud', 'Suite', 50000.00);

-- --------------------------------------------------------

--
-- Structure de la table `utilisateur`
--

CREATE TABLE `utilisateur` (
  `id` bigint(20) NOT NULL,
  `actif` bit(1) NOT NULL,
  `mot_de_passe` varchar(100) NOT NULL,
  `nom_complet` varchar(255) DEFAULT NULL,
  `nom_utilisateur` varchar(255) NOT NULL,
  `role` enum('DIRECTEUR','GOUVERNANTE','RECEPTIONNISTE') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `utilisateur`
--

INSERT INTO `utilisateur` (`id`, `actif`, `mot_de_passe`, `nom_complet`, `nom_utilisateur`, `role`) VALUES
(1, b'1', '$2a$10$RckoFzulSEUCV3Fe3Ttxyu8OJgOPlYFQyKE1DvXc/udRwRRTZFZd2', 'Directeur de l\'hôtel', 'directeur', 'DIRECTEUR'),
(2, b'1', '$2a$10$yK3BHpKuNwpwLw/pgvPxxOYw8.SUlWztheBgI/qC71XtnO0dCwSwa', 'Réceptionniste', 'reception', 'RECEPTIONNISTE'),
(3, b'1', '$2a$10$R8Krfg6R7LFTquxHsz9cNePgXEmXxoAs1sfejUG2a4.HY48eEQ./.', 'Gouvernante', 'gouvernante', 'GOUVERNANTE');

--
-- Index pour les tables déchargées
--

--
-- Index pour la table `chambre`
--
ALTER TABLE `chambre`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKg2ur8w5b6ysnq69ud1akrfjke` (`numero`),
  ADD KEY `FK54i0f512qtenkormu4i4tclvg` (`type_chambre_id`);

--
-- Index pour la table `client`
--
ALTER TABLE `client`
  ADD PRIMARY KEY (`id`);

--
-- Index pour la table `facture`
--
ALTER TABLE `facture`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKohh2s2qfc42flpuj3tby1wdn4` (`numero`),
  ADD UNIQUE KEY `UKsh4ic8rj0iluqcdnm7v6ug1qk` (`sejour_id`);

--
-- Index pour la table `journal_action`
--
ALTER TABLE `journal_action`
  ADD PRIMARY KEY (`id`);

--
-- Index pour la table `reservation`
--
ALTER TABLE `reservation`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKdqj45imhck9x1xd2b8l3oi05t` (`chambre_id`),
  ADD KEY `FKoewar6f18rkn4iptr6da4oysv` (`client_id`);

--
-- Index pour la table `saison`
--
ALTER TABLE `saison`
  ADD PRIMARY KEY (`id`);

--
-- Index pour la table `sejour`
--
ALTER TABLE `sejour`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKp257464sslq66deharhkfere1` (`reservation_id`);

--
-- Index pour la table `service_annexe`
--
ALTER TABLE `service_annexe`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKjnajpvldosserhtnnmy2mtkq` (`libelle`);

--
-- Index pour la table `service_consomme`
--
ALTER TABLE `service_consomme`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FK2umu2sep3hlne2vasbve53jd8` (`sejour_id`),
  ADD KEY `FK5tc2139fb5r08allpck211b1i` (`service_id`);

--
-- Index pour la table `type_chambre`
--
ALTER TABLE `type_chambre`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKn12e0sixmp8e14c1niyebuveg` (`libelle`);

--
-- Index pour la table `utilisateur`
--
ALTER TABLE `utilisateur`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKqaujre9c9usfu26gt36onlblk` (`nom_utilisateur`);

--
-- AUTO_INCREMENT pour les tables déchargées
--

--
-- AUTO_INCREMENT pour la table `chambre`
--
ALTER TABLE `chambre`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT pour la table `client`
--
ALTER TABLE `client`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT pour la table `facture`
--
ALTER TABLE `facture`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT pour la table `journal_action`
--
ALTER TABLE `journal_action`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT pour la table `reservation`
--
ALTER TABLE `reservation`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT pour la table `saison`
--
ALTER TABLE `saison`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT pour la table `sejour`
--
ALTER TABLE `sejour`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT pour la table `service_annexe`
--
ALTER TABLE `service_annexe`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT pour la table `service_consomme`
--
ALTER TABLE `service_consomme`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT pour la table `type_chambre`
--
ALTER TABLE `type_chambre`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT pour la table `utilisateur`
--
ALTER TABLE `utilisateur`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- Contraintes pour les tables déchargées
--

--
-- Contraintes pour la table `chambre`
--
ALTER TABLE `chambre`
  ADD CONSTRAINT `FK54i0f512qtenkormu4i4tclvg` FOREIGN KEY (`type_chambre_id`) REFERENCES `type_chambre` (`id`);

--
-- Contraintes pour la table `facture`
--
ALTER TABLE `facture`
  ADD CONSTRAINT `FK54wewtck42l02pm91880x7bwy` FOREIGN KEY (`sejour_id`) REFERENCES `sejour` (`id`);

--
-- Contraintes pour la table `reservation`
--
ALTER TABLE `reservation`
  ADD CONSTRAINT `FKdqj45imhck9x1xd2b8l3oi05t` FOREIGN KEY (`chambre_id`) REFERENCES `chambre` (`id`),
  ADD CONSTRAINT `FKoewar6f18rkn4iptr6da4oysv` FOREIGN KEY (`client_id`) REFERENCES `client` (`id`);

--
-- Contraintes pour la table `sejour`
--
ALTER TABLE `sejour`
  ADD CONSTRAINT `FKjvqobupeqi7yrqmqc98wsf7g3` FOREIGN KEY (`reservation_id`) REFERENCES `reservation` (`id`);

--
-- Contraintes pour la table `service_consomme`
--
ALTER TABLE `service_consomme`
  ADD CONSTRAINT `FK2umu2sep3hlne2vasbve53jd8` FOREIGN KEY (`sejour_id`) REFERENCES `sejour` (`id`),
  ADD CONSTRAINT `FK5tc2139fb5r08allpck211b1i` FOREIGN KEY (`service_id`) REFERENCES `service_annexe` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
