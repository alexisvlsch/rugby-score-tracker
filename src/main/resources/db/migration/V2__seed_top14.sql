-- Top 14 2026-27: competition and its 14 clubs

INSERT INTO competition (id, name, season, bonus_rule)
VALUES (1, 'Top 14', '2026-27', 'LNR');

INSERT INTO team (id, name, short_name, city, stadium) VALUES
    (1,  'Aviron Bayonnais',         'Bayonne',     'Bayonne',     'Stade Jean-Dauger'),
    (2,  'Union Bordeaux-Bègles',    'UBB',         'Bordeaux',    'Stade Chaban-Delmas'),
    (3,  'Castres Olympique',        'Castres',     'Castres',     'Stade Pierre-Fabre'),
    (4,  'ASM Clermont Auvergne',    'Clermont',    'Clermont-Ferrand', 'Stade Marcel-Michelin'),
    (5,  'Stade Rochelais',          'La Rochelle', 'La Rochelle', 'Stade Marcel-Deflandre'),
    (6,  'LOU Rugby',                'Lyon',        'Lyon',        'Matmut Stadium de Gerland'),
    (7,  'Montpellier Hérault Rugby','Montpellier', 'Montpellier', 'GGL Stadium'),
    (8,  'Section Paloise',          'Pau',         'Pau',         'Stade du Hameau'),
    (9,  'USA Perpignan',            'Perpignan',   'Perpignan',   'Stade Aimé-Giral'),
    (10, 'Racing 92',                'Racing',      'Nanterre',    'Paris La Défense Arena'),
    (11, 'Stade Français Paris',     'Stade Français', 'Paris',    'Stade Jean-Bouin'),
    (12, 'RC Toulon',                'Toulon',      'Toulon',      'Stade Mayol'),
    (13, 'Stade Toulousain',         'Toulouse',    'Toulouse',    'Stade Ernest-Wallon'),
    (14, 'RC Vannes',                'Vannes',      'Vannes',      'Stade de la Rabine');

INSERT INTO competition_team (competition_id, team_id)
SELECT 1, id FROM team;

-- explicit ids were used above: move the sequences past them
SELECT setval(pg_get_serial_sequence('competition', 'id'), (SELECT MAX(id) FROM competition));
SELECT setval(pg_get_serial_sequence('team', 'id'), (SELECT MAX(id) FROM team));
