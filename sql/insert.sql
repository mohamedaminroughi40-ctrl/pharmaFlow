USE pharmaflow;
SET NAMES utf8mb4;

-- Additional stocks (id_stock = 1 already exists as 'Stock principal')
INSERT INTO stock (id_stock, label_stock, adresse_stock) VALUES
  (2, 'Réserve arrière-boutique', 'Officine - Zone réserve'),
  (3, 'Chambre froide (2°C - 8°C)', 'Officine - Zone réfrigérée')
ON DUPLICATE KEY UPDATE label_stock = VALUES(label_stock), adresse_stock = VALUES(adresse_stock);

-- Suppliers (fournisseur)
INSERT INTO fournisseur (id_fourn, nom_fourn, email_fourn, tele_fourn, adresse_fourn) VALUES
  (1, 'Laboratoires Atlas Santé', 'commandes@atlassante.ma', '0522441100', '14 Boulevard Abdelmoumen, Casablanca'),
  (2, 'MedDistrib Nord', 'ventes@meddistrib.ma', '0539321840', '88 Avenue Hafid Ibrahim, Tanger'),
  (3, 'BioPharma Maghreb', 'contact@biopharmamag.ma', '0537702915', '25 Rue Patrice Lumumba, Rabat'),
  (4, 'Parapharma Express', 'orders@paraexpress.ma', '0524438890', '9 Avenue Mohammed V, Marrakech'),
  (5, 'HygiaLabo Distribution', 'service@hygialabo.ma', '0522985512', '102 Zone Industrielle Sidi Bernoussi, Casablanca')
ON DUPLICATE KEY UPDATE nom_fourn = VALUES(nom_fourn);

-- Medications & parapharmacy products (medicament)
INSERT INTO medicament (id_med, nom_med, desc_med, prix_unitaire, seuil_minimal) VALUES
  (1,  'Doliprane 1000 mg', 'Paracétamol comprimés boîte de 8', 24.50, 25),
  (2,  'Augmentin 1g/125mg', 'Amoxicilline / acide clavulanique suspension ou comprimés', 89.00, 15),
  (3,  'Advil 200 mg', 'Ibuprofène dragées anti-inflammatoires boîte de 20', 32.00, 20),
  (4,  'Aerius 5 mg', 'Desloratadine antihistaminique boîte de 15', 68.50, 12),
  (5,  'Spasfon Lyoc', 'Phloroglucinol antispasmodique boîte de 10', 41.00, 15),
  (6,  'Kardegic 75 mg', 'Acétylsalicylate de lysine sachet boîte de 30', 36.80, 20),
  (7,  'Glucophage 850 mg', 'Metformine comprimés pelliculés boîte de 30', 54.00, 15),
  (8,  'Biafine Émulsion', 'Émulsion cutanée apaisante tube 93 g', 74.00, 10),
  (9,  'Vitamine D3 1000 UI', 'Complément alimentaire solution buvable', 62.00, 18),
  (10, 'Lantus SoloStar 100 UI/mL', 'Insuline glargine stylo prérempli (chaîne du froid)', 345.00, 8),
  (11, 'Gel Hydroalcoolique 500 mL', 'Solution désinfectante mains parapharmacie', 45.00, 20),
  (12, 'Smecta Fraise', 'Diosmectite poudre pour suspension buvable boîte de 30', 58.00, 14)
ON DUPLICATE KEY UPDATE nom_med = VALUES(nom_med), prix_unitaire = VALUES(prix_unitaire);

-- Extra categories (categories 1..10 already exist in seed data)
INSERT INTO categorie (id_cat, label_cat, desc_cat) VALUES
  (11, 'ORL et respiratoire', 'Gorge, nez et toux'),
  (12, 'Ophtalmologie', 'Soins et collyres oculaires')
ON DUPLICATE KEY UPDATE label_cat = VALUES(label_cat);

-- Additional pharmacists (id_pharm = 1 already exists as 'admin')
-- Format "sel$hash" (SHA-256)
INSERT INTO pharmacien (id_pharm, nom_pharm, prenom_pharm, login_pharm, password_pharm, tele_pharm, email_pharm) VALUES
  (2, 'El Mansouri', 'Youssef', 'yelmansouri',
   '9a4f12c8e3b701d5a82c4e6f910b3d7a$4b8e2c1f90a7d6e53f2a1c8b7e6d5f4a3c2b1a098f7e6d5c4b3a291807f6e5d4',
   '0661123456', 'y.elmansouri@pharmaflow.local'),
  (3, 'Bennani', 'Salma', 'sbennani',
   '3f7a91e2b4c608d1e5f7a9b3c1d5e7f9$8e7d6c5b4a39281706f5e4d3c2b1a0987654321fedcba0987654321fedcba09',
   '0662987654', 's.bennani@pharmaflow.local'),
  (4, 'Tazi', 'Karim', 'ktazi',
   '5c1e8b3a7f902d4e6b8a0c2e4f6a8b0d$1a2b3c4d5e6f708192a3b4c5d6e7f8091a2b3c4d5e6f708192a3b4c5d6e7f809',
   '0663456789', 'k.tazi@pharmaflow.local')
ON DUPLICATE KEY UPDATE nom_pharm = VALUES(nom_pharm);

-- Clients (client)
INSERT INTO client (id_cl, nom_cl, prenom_cl, email_cl, tele_cl, adresse_cl) VALUES
  (1, 'Alaoui', 'Nadia', 'nadia.alaoui@example.ma', '0665112233', '12 Rue des Orangers, Rabat'),
  (2, 'Chraibi', 'Mehdi', 'mehdi.chraibi@example.ma', '0667223344', '45 Boulevard Zerktouni, Casablanca'),
  (3, 'Fassi', 'Houda', NULL, '0670334455', '7 Place du 16 Novembre, Marrakech'),
  (4, 'Idrissi', 'Omar', 'omar.idrissi@example.ma', '0668445566', NULL),
  (5, 'Kettani', 'Zineb', 'zineb.kettani@example.ma', '0669556677', '19 Avenue Pasteur, Tanger'),
  (6, 'Lahlou', 'Tariq', NULL, '0671667788', '33 Rue Ibn Sina, Fès'),
  (7, 'Mansouri', 'Sofia', 'sofia.mansouri@example.ma', '0664778899', '51 Quartier Gauthier, Casablanca'),
  (8, 'Ouali', 'Amine', 'amine.ouali@example.ma', '0672889900', '28 Avenue Hassan II, Agadir')
ON DUPLICATE KEY UPDATE nom_cl = VALUES(nom_cl);
-- appartenir : Medicament <-> Categorie (N-N)
INSERT INTO appartenir (id_med, id_cat) VALUES
  (1, 1),  -- Doliprane 1000 mg -> Antalgique et antipyrétique
  (2, 2),  -- Augmentin 1g/125mg -> Antibiotique
  (3, 1),  -- Advil 200 mg -> Antalgique et antipyrétique
  (3, 3),  -- Advil 200 mg -> Anti-inflammatoire
  (4, 4),  -- Aerius 5 mg -> Antiallergique
  (5, 5),  -- Spasfon Lyoc -> Gastro-entérologie
  (6, 6),  -- Kardegic 75 mg -> Cardiologie
  (7, 7),  -- Glucophage 850 mg -> Diabète
  (8, 8),  -- Biafine Émulsion -> Dermatologie
  (9, 9),  -- Vitamine D3 1000 UI -> Vitamines et compléments
  (10, 7), -- Lantus SoloStar -> Diabète
  (11, 10),-- Gel Hydroalcoolique -> Parapharmacie
  (12, 5)  -- Smecta Fraise -> Gastro-entérologie
ON DUPLICATE KEY UPDATE id_cat = VALUES(id_cat);

-- garantir : Fournisseur <-> Medicament
INSERT INTO garantir (id_fourn, id_med) VALUES
  (1, 1), (1, 2), (1, 3), (1, 6),
  (2, 4), (2, 5), (2, 12),
  (3, 7), (3, 9), (3, 10),
  (4, 8), (4, 11),
  (5, 1), (5, 8), (5, 11)
ON DUPLICATE KEY UPDATE id_med = VALUES(id_med);

-- stocker : Stock <-> Medicament (quantite_stock >= 0)
INSERT INTO stocker (id_stock, id_med, quantite_stock) VALUES
  (1, 1,  80),  -- Stock principal
  (1, 2,  35),
  (1, 3,  50),
  (1, 4,  24),
  (1, 5,  30),
  (1, 6,  40),
  (1, 7,  28),
  (1, 8,  18),
  (1, 9,  45),
  (1, 11, 60),
  (1, 12, 22),
  (2, 1,  120), -- Réserve arrière-boutique
  (2, 3,  90),
  (2, 11, 100),
  (3, 10, 25)  -- Chambre froide (Lantus)
ON DUPLICATE KEY UPDATE quantite_stock = VALUES(quantite_stock);

-- remplir : Fournisseur <-> Stock (quantite_fourn > 0)
INSERT INTO remplir (id_fourn, id_stock, quantite_fourn) VALUES
  (1, 1, 200),
  (1, 2, 150),
  (2, 1, 120),
  (3, 1, 110),
  (3, 3, 40),
  (4, 1, 90),
  (4, 2, 120),
  (5, 2, 80)
ON DUPLICATE KEY UPDATE quantite_fourn = VALUES(quantite_fourn);

-- demander : Fournisseur <-> Medicament (quantite_dem > 0)
INSERT INTO demander (id_fourn, id_med, quantite_dem) VALUES
  (1, 2,  30),
  (2, 4,  20),
  (3, 10, 15),
  (4, 8,  25),
  (5, 1,  60)
ON DUPLICATE KEY UPDATE quantite_dem = VALUES(quantite_dem);

-- vente : gerer par un pharmacien (id_pharm)
INSERT INTO vente (id_vt, date_vt, montant_total, id_pharm) VALUES
  (1, '2026-12-01 09:15:00', 113.00, 1), -- 2x Doliprane (49.00) + 2x Advil (64.00)
  (2, '2026-12-02 11:40:00', 89.00,  2), -- 1x Augmentin (89.00)
  (3, '2026-12-03 16:05:00', 162.50, 2), -- 1x Aerius (68.50) + 1x Glucophage (54.00) + 1x Spasfon (41.00) -> 163.50 (see acheter below)
  (4, '2026-12-04 10:20:00', 148.00, 3), -- 2x Biafine (148.00)
  (5, '2026-12-05 14:50:00', 345.00, 1), -- 1x Lantus SoloStar (345.00)
  (6, '2026-12-06 18:10:00', 135.00, 4), -- 3x Gel Hydroalcoolique (135.00)
  (7, '2026-12-07 09:45:00', 131.60, 2), -- 2x Kardegic (73.60) + 1x Smecta (58.00)
  (8, '2026-12-08 17:30:00', 186.00, 3)  -- 3x Vitamine D3 (186.00)
ON DUPLICATE KEY UPDATE montant_total = VALUES(montant_total);

-- acheter : relation ternaire Vente - Medicament - Client (quantite_med > 0)
INSERT INTO acheter (id_vt, id_med, id_cl, quantite_med) VALUES
  (1, 1,  1, 2),
  (1, 3,  1, 2),
  (2, 2,  2, 1),
  (3, 4,  3, 1),
  (3, 7,  3, 1),
  (3, 5,  3, 1),
  (4, 8,  4, 2),
  (5, 10, 5, 1),
  (6, 11, 6, 3),
  (7, 6,  7, 2),
  (7, 12, 7, 1),
  (8, 9,  8, 3)
ON DUPLICATE KEY UPDATE quantite_med = VALUES(quantite_med);
