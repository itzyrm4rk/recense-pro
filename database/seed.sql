-- Jeu de données réaliste : 12 personnes réparties sur 8 régions du Cameroun
-- À exécuter dans recense_pro_db après le démarrage de l'application (création des tables)
USE recense_pro_db;

INSERT INTO localisation (region, departement, arrondissement, quartier) VALUES
('Sud', 'Mvila', 'Ebolowa 1er', 'Nko''ovos'),
('Centre', 'Mfoundi', 'Yaoundé 1er', 'Bastos'),
('Centre', 'Mfoundi', 'Yaoundé 3e', 'Ngoa-Ekelle'),
('Littoral', 'Wouri', 'Douala 1er', 'Bonanjo'),
('Littoral', 'Wouri', 'Douala 5e', 'Makepe'),
('Ouest', 'Mifi', 'Bafoussam 1er', 'Tamdja'),
('Ouest', 'Menoua', 'Dschang', 'Foto'),
('Nord', 'Bénoué', 'Garoua 1er', 'Marouaré'),
('Extrême-Nord', 'Diamaré', 'Maroua 1er', 'Domayo'),
('Nord-Ouest', 'Mezam', 'Bamenda 1er', 'Nkwen'),
('Sud-Ouest', 'Fako', 'Limbe 1er', 'Down Beach');

INSERT INTO person (numero_cni, nom, prenom, date_naissance, sexe, telephone, profession, situation_matrimoniale, nombre_enfants, localisation_id) VALUES
('112233445', 'MBALLA', 'Jean Pierre', '1998-04-12', 'MASCULIN', '677112233', 'Enseignant', 'MARIE', 2, 1),
('112233446', 'EYENGA', 'Marie Claire', '1994-08-23', 'FEMININ', '677223344', 'Infirmière', 'CELIBATAIRE', 1, 1),
('223344551', 'ATANGANA', 'Paul', '1985-01-15', 'MASCULIN', '699112233', 'Ingénieur Informatique', 'MARIE', 3, 2),
('223344552', 'NGONO', 'Sophie', '2001-06-30', 'FEMININ', '655443322', 'Étudiante', 'CELIBATAIRE', 0, 3),
('334455661', 'DOUALA BELL', 'Henri', '1979-11-05', 'MASCULIN', '691223344', 'Commerçant', 'MARIE', 4, 4),
('334455662', 'KAMGA', 'Brice', '1992-03-18', 'MASCULIN', '670998877', 'Comptable', 'CELIBATAIRE', 0, 5),
('445566771', 'FOTSO', 'Nadine', '1990-07-09', 'FEMININ', '695667788', 'Pharmacienne', 'MARIE', 2, 6),
('445566772', 'TCHOUA', 'Alain', '1988-12-01', 'MASCULIN', '674556677', 'Chercheur', 'DIVORCE', 1, 7),
('556677881', 'BOUBA', 'Amadou', '1982-05-14', 'MASCULIN', '696112200', 'Éleveur', 'MARIE', 5, 8),
('667788991', 'AISSATOU', 'Ibrahim', '1996-02-28', 'FEMININ', '698445566', 'Couturière', 'MARIE', 2, 9),
('778899001', 'NFOR', 'Samuel', '1991-09-17', 'MASCULIN', '678334455', 'Architecte', 'CELIBATAIRE', 0, 10),
('889900111', 'ENDELEY', 'Grace', '1987-10-22', 'FEMININ', '675889900', 'Avocate', 'VEUF', 2, 11);
