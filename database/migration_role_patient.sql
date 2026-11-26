-- Migration si la base existe déjà (sans rôle PATIENT)
USE miage_health;

ALTER TABLE utilisateur
    MODIFY role ENUM('ADMIN','SECRETAIRE','MEDECIN','INFIRMIER','COMPTABLE','PATIENT') NOT NULL;

ALTER TABLE utilisateur
    ADD COLUMN IF NOT EXISTS id_patient INT NULL,
    ADD CONSTRAINT fk_utilisateur_patient FOREIGN KEY (id_patient) REFERENCES patient(id_patient);

INSERT INTO utilisateur (login, mot_de_passe, nom, prenom, role, id_patient)
SELECT 'patient', '2295ff7a8bd8b3f2884c6482146e3ded0417f72072c079fbe223e13e83a0388e', 'Koné', 'Marie', 'PATIENT', 1
WHERE NOT EXISTS (SELECT 1 FROM utilisateur WHERE login = 'patient');
