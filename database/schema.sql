-- ============================================================
-- MIAGE Health — Base de données  (bdconsultation)
-- Deux acteurs : Administrateur (secrétaire) et Médecin.
-- Exécuter :  mysql -u root -p < database/schema.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS bdconsultation
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE bdconsultation;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS operation_trace;
DROP TABLE IF EXISTS facture;
DROP TABLE IF EXISTS traitement;
DROP TABLE IF EXISTS consultation;
DROP TABLE IF EXISTS report_rdv;
DROP TABLE IF EXISTS rendez_vous;
DROP TABLE IF EXISTS assurance_patient;
DROP TABLE IF EXISTS assurance;
DROP TABLE IF EXISTS service;
DROP TABLE IF EXISTS patient;
DROP TABLE IF EXISTS medecin;
DROP TABLE IF EXISTS administrateur;
SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- Comptes
-- ============================================================
CREATE TABLE administrateur (
    id_admin      INT AUTO_INCREMENT PRIMARY KEY,
    nom           VARCHAR(100) NOT NULL,
    prenom        VARCHAR(100) NOT NULL,
    login         VARCHAR(50)  NOT NULL UNIQUE,
    mot_de_passe  VARCHAR(128) NOT NULL COMMENT 'SHA-256',
    email         VARCHAR(150) DEFAULT NULL,
    actif         TINYINT(1)   NOT NULL DEFAULT 1,
    date_creation TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE medecin (
    id_medecin    INT AUTO_INCREMENT PRIMARY KEY,
    nom           VARCHAR(100) NOT NULL,
    prenom        VARCHAR(100) NOT NULL,
    login         VARCHAR(50)  NOT NULL UNIQUE,
    mot_de_passe  VARCHAR(128) NOT NULL COMMENT 'SHA-256',
    contact       VARCHAR(20)  DEFAULT NULL,
    email         VARCHAR(150) DEFAULT NULL,
    grade         VARCHAR(50)  NOT NULL,
    specialite    VARCHAR(100) NOT NULL,
    cni           VARCHAR(20)  DEFAULT NULL,
    disponible    TINYINT(1)   NOT NULL DEFAULT 1,
    actif         TINYINT(1)   NOT NULL DEFAULT 1,
    date_creation TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- Référentiels
-- ============================================================
CREATE TABLE service (
    id_service  INT AUTO_INCREMENT PRIMARY KEY,
    libelle     VARCHAR(150) NOT NULL,
    description TEXT DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE patient (
    id_patient     INT AUTO_INCREMENT PRIMARY KEY,
    numero_dossier VARCHAR(20)  NOT NULL UNIQUE,
    nom            VARCHAR(100) NOT NULL,
    prenom         VARCHAR(100) NOT NULL,
    date_naissance DATE         DEFAULT NULL,
    lieu_naissance VARCHAR(100) DEFAULT NULL,
    sexe           ENUM('M','F') NOT NULL DEFAULT 'M',
    cni            VARCHAR(20)  DEFAULT NULL,
    telephone      VARCHAR(20)  DEFAULT NULL,
    email          VARCHAR(150) DEFAULT NULL,
    profession     VARCHAR(100) DEFAULT NULL,
    groupe_sanguin VARCHAR(5)   DEFAULT NULL,
    antecedents    TEXT         DEFAULT NULL,
    adresse        VARCHAR(255) DEFAULT NULL,
    photo          LONGTEXT     DEFAULT NULL,
    date_creation  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE assurance (
    id_assurance INT AUTO_INCREMENT PRIMARY KEY,
    nom          VARCHAR(150) NOT NULL,
    taux_prise_en_charge DECIMAL(5,2) NOT NULL DEFAULT 0.00 COMMENT '% pris en charge',
    contact      VARCHAR(30)  DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE assurance_patient (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    id_patient    INT NOT NULL,
    id_assurance  INT NOT NULL,
    numero_police VARCHAR(50) DEFAULT NULL,
    actif         TINYINT(1)  NOT NULL DEFAULT 1,
    FOREIGN KEY (id_patient)   REFERENCES patient(id_patient),
    FOREIGN KEY (id_assurance) REFERENCES assurance(id_assurance)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- Rendez-vous et reports
-- ============================================================
CREATE TABLE rendez_vous (
    id_rdv        INT AUTO_INCREMENT PRIMARY KEY,
    id_patient    INT NOT NULL,
    id_medecin    INT NOT NULL,
    id_admin      INT DEFAULT NULL COMMENT 'Admin ayant créé le RDV',
    date_rdv      DATETIME NOT NULL,
    motif         VARCHAR(255) DEFAULT NULL,
    urgence       TINYINT(1)   NOT NULL DEFAULT 0,
    statut        ENUM('EN_ATTENTE','CONFIRME','REPORTE','TERMINE','ANNULE') NOT NULL DEFAULT 'EN_ATTENTE',
    notes         TEXT DEFAULT NULL,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_patient) REFERENCES patient(id_patient),
    FOREIGN KEY (id_medecin) REFERENCES medecin(id_medecin),
    FOREIGN KEY (id_admin)   REFERENCES administrateur(id_admin)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Le médecin reporte un RDV -> l'admin est notifié (notif_admin_lue = 0)
CREATE TABLE report_rdv (
    id_report       INT AUTO_INCREMENT PRIMARY KEY,
    id_rdv          INT NOT NULL,
    id_medecin      INT NOT NULL,
    ancienne_date   DATETIME NOT NULL,
    nouvelle_date   DATETIME NOT NULL,
    motif_report    VARCHAR(255) DEFAULT NULL,
    notif_admin_lue TINYINT(1)   NOT NULL DEFAULT 0,
    date_report     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_rdv)     REFERENCES rendez_vous(id_rdv),
    FOREIGN KEY (id_medecin) REFERENCES medecin(id_medecin)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- Consultation, traitements, facture
-- ============================================================
CREATE TABLE consultation (
    id_consultation    INT AUTO_INCREMENT PRIMARY KEY,
    id_patient         INT NOT NULL,
    id_medecin         INT NOT NULL,
    id_rdv             INT DEFAULT NULL,
    id_service         INT NOT NULL,
    date_consultation  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    taille             VARCHAR(6)   DEFAULT NULL,
    poids              VARCHAR(6)   DEFAULT NULL,
    temperature        VARCHAR(5)   DEFAULT NULL,
    tension            VARCHAR(10)  DEFAULT NULL,
    pouls              VARCHAR(5)   DEFAULT NULL,
    motif_consultation VARCHAR(255) DEFAULT NULL,
    diagnostic         TEXT         DEFAULT NULL,
    prescription       TEXT         DEFAULT NULL,
    acte_medical       VARCHAR(255) DEFAULT NULL,
    acte_consultation  VARCHAR(255) DEFAULT NULL,
    autres             TEXT         DEFAULT NULL,
    date_controle      DATE         DEFAULT NULL,
    statut             ENUM('EN_COURS','TERMINEE','ANNULEE') NOT NULL DEFAULT 'EN_COURS',
    date_creation      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_patient) REFERENCES patient(id_patient),
    FOREIGN KEY (id_medecin) REFERENCES medecin(id_medecin),
    FOREIGN KEY (id_rdv)     REFERENCES rendez_vous(id_rdv),
    FOREIGN KEY (id_service) REFERENCES service(id_service)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE traitement (
    id_traitement   INT AUTO_INCREMENT PRIMARY KEY,
    id_consultation INT NOT NULL,
    libelle         VARCHAR(255) NOT NULL,
    type            ENUM('MEDICAMENT','ACTE_MEDICAL','EXAMEN','AUTRE') NOT NULL DEFAULT 'MEDICAMENT',
    dosage          VARCHAR(100) DEFAULT NULL,
    duree           VARCHAR(50)  DEFAULT NULL,
    quantite        INT          NOT NULL DEFAULT 1,
    prix_unitaire   DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    notes           TEXT         DEFAULT NULL,
    FOREIGN KEY (id_consultation) REFERENCES consultation(id_consultation)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE facture (
    id_facture           INT AUTO_INCREMENT PRIMARY KEY,
    id_consultation      INT NOT NULL,
    numero_facture       VARCHAR(30) NOT NULL UNIQUE,
    date_facture         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    montant_soins        DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    montant_consultation DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    montant_total        DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    taux_assurance1      DECIMAL(5,2)  NOT NULL DEFAULT 0.00,
    montant_assurance1   DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    taux_assurance2      DECIMAL(5,2)  NOT NULL DEFAULT 0.00,
    montant_assurance2   DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    montant_patient      DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    montant_paye         DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    statut               ENUM('EMISE','PARTIELLE','PAYEE','ANNULEE') NOT NULL DEFAULT 'EMISE',
    notes_caisse         TEXT DEFAULT NULL,
    FOREIGN KEY (id_consultation) REFERENCES consultation(id_consultation)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- Traçabilité des opérations
-- ============================================================
CREATE TABLE operation_trace (
    id_trace       INT AUTO_INCREMENT PRIMARY KEY,
    acteur         VARCHAR(150) DEFAULT NULL,
    action         VARCHAR(100) NOT NULL,
    details        TEXT DEFAULT NULL,
    date_operation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- DONNÉES INITIALES
-- ============================================================

-- Administrateur / secrétaire  (login: admin  |  mot de passe: admin)
INSERT INTO administrateur (nom, prenom, login, mot_de_passe, email) VALUES
('Kouassi', 'Admin', 'admin',
 '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918',
 'admin@miagehealth.ci');

-- Médecins  (mot de passe: 1234)
INSERT INTO medecin (nom, prenom, login, mot_de_passe, contact, grade, specialite) VALUES
('Konan',  'Aya',    'dr.konan',  '03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4', '0700000001', 'Praticien',   'Médecine générale'),
('Diallo', 'Moussa', 'dr.diallo', '03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4', '0700000002', 'Spécialiste', 'Cardiologie');

INSERT INTO service (libelle) VALUES
('Médecine générale'), ('Cardiologie'), ('Pédiatrie'),
('Gynécologie'), ('Chirurgie'), ('Laboratoire'), ('Radiologie'), ('Urgences');

INSERT INTO assurance (nom, taux_prise_en_charge, contact) VALUES
('NSIA Assurances', 80.00, '27 20 25 25 25'),
('Allianz CI',      75.00, '27 20 30 30 30'),
('CMU',             70.00, '27 20 70 70 70'),
('CGRAE',           85.00, '27 20 50 50 50'),
('Sanlam',          60.00, '27 20 60 60 60');

INSERT INTO patient (numero_dossier, nom, prenom, date_naissance, lieu_naissance, sexe, telephone, groupe_sanguin, antecedents, adresse) VALUES
('DOS-2026-001', 'Koné',   'Marie',   '1985-03-12', 'Abidjan', 'F', '0701020304', 'A+', 'Aucun',          'Cocody, Abidjan'),
('DOS-2026-002', 'Yao',    'Paul',    '1992-07-25', 'Bouaké',  'M', '0505060708', 'O+', 'Diabète type 2', 'Marcory, Abidjan'),
('DOS-2026-003', 'Sanogo', 'Aminata', '1978-11-08', 'Korhogo', 'F', '0102030405', 'B-', 'Hypertension',   'Yopougon, Abidjan');

-- Assurances des patients (Aminata en a deux)
INSERT INTO assurance_patient (id_patient, id_assurance, numero_police) VALUES
(1, 1, 'NSIA-2026-001'),
(2, 3, 'AMU-2026-002'),
(3, 2, 'ALL-2026-003'),
(3, 4, 'CGRAE-2026-003');

-- Rendez-vous (dr.konan = médecin 1) : aujourd'hui + à venir
INSERT INTO rendez_vous (id_patient, id_medecin, id_admin, date_rdv, motif, statut) VALUES
(1, 1, 1, TIMESTAMP(CURDATE(), '09:30:00'), 'Consultation de suivi', 'CONFIRME'),
(2, 1, 1, TIMESTAMP(CURDATE(), '11:00:00'), 'Douleurs abdominales',  'EN_ATTENTE'),
(3, 1, 1, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 3 DAY), '10:00:00'), 'Contrôle tension', 'CONFIRME'),
(1, 2, 1, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 5 DAY), '14:30:00'), 'Bilan cardiaque',  'EN_ATTENTE');

-- Consultations : deux en cours (à compléter par le médecin) + une terminée prête pour la caisse
INSERT INTO consultation (id_patient, id_medecin, id_service, date_consultation, motif_consultation, statut) VALUES
(1, 1, 1, NOW(), 'Consultation de suivi', 'EN_COURS'),
(2, 1, 1, NOW(), 'Douleurs abdominales',  'EN_COURS');

INSERT INTO consultation (id_patient, id_medecin, id_service, date_consultation, taille, poids, temperature, tension, pouls,
                          motif_consultation, diagnostic, prescription, acte_medical, statut) VALUES
(1, 1, 1, NOW(), '168', '62', '37.2', '12/8', '74',
 'Fièvre et fatigue', 'Paludisme simple', 'Repos + traitement antipaludique', 'Prise de température', 'TERMINEE');

-- Traitements de la consultation terminée (#3) — base de la facture
INSERT INTO traitement (id_consultation, libelle, type, dosage, duree, quantite, prix_unitaire) VALUES
(3, 'Paracétamol',      'MEDICAMENT', '500mg, 3x/j', '5 jours', 2, 1500.00),
(3, 'Amoxicilline',     'MEDICAMENT', '1g, 2x/j',    '7 jours', 1, 3500.00),
(3, 'Analyse sanguine', 'EXAMEN',     NULL,          NULL,      1, 12000.00);

-- ============================================================
-- Identifiants de démonstration
--   Administrateur : admin / admin
--   Médecin        : dr.konan / 1234   et   dr.diallo / 1234
-- ============================================================
