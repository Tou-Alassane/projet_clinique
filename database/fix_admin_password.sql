-- Exécuter si la connexion admin/admin échoue (ancienne base ou mauvais hash)
USE miage_health;

UPDATE utilisateur
SET mot_de_passe = '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918',
    actif = TRUE
WHERE login = 'admin';

-- Si aucun admin n'existe :
INSERT INTO utilisateur (login, mot_de_passe, nom, prenom, role, actif)
SELECT 'admin', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'Kouassi', 'Admin', 'ADMIN', TRUE
WHERE NOT EXISTS (SELECT 1 FROM utilisateur WHERE login = 'admin');
