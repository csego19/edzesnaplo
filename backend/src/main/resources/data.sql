INSERT INTO edzesterv (nev, nehezseg, becsult_ido_perc, aktiv_naptarban, kezdo_datum, heti_alkalom) VALUES ('Kardió nap', 'Kezdő', 45, true, '2026-12-07', 3);
INSERT INTO edzesterv (nev, nehezseg, becsult_ido_perc, aktiv_naptarban, kezdo_datum, heti_alkalom) VALUES ('Felsőtest edzés', 'Középhaladó', 60, true, '2026-12-08', 2);

INSERT INTO gyakorlat (nev, izomcsoport, sorozat, ismetles) VALUES ('Futás', 'Kardió', 1, 30);
INSERT INTO gyakorlat (nev, izomcsoport, sorozat, ismetles) VALUES ('Kerékpározás', 'Kardió', 1, 20);
INSERT INTO gyakorlat (nev, izomcsoport, sorozat, ismetles) VALUES ('Fekvenyomás', 'Mell', 4, 10);
INSERT INTO gyakorlat (nev, izomcsoport, sorozat, ismetles) VALUES ('Lehúzás csigán', 'Hát', 4, 12);

INSERT INTO edzesterv_gyakorlat (edzesterv_id, gyakorlat_id) VALUES (1, 1);
INSERT INTO edzesterv_gyakorlat (edzesterv_id, gyakorlat_id) VALUES (1, 2);
INSERT INTO edzesterv_gyakorlat (edzesterv_id, gyakorlat_id) VALUES (2, 3);
INSERT INTO edzesterv_gyakorlat (edzesterv_id, gyakorlat_id) VALUES (2, 4);