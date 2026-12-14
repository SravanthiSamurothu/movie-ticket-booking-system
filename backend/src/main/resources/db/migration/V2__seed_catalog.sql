INSERT INTO movies (id, title, overview, duration_minutes, language, rating, poster_url, release_date) VALUES
('10000000-0000-0000-0000-000000000001', 'The Last Horizon',
 'A small crew sets out to find a habitable world beyond the edge of known space.', 128, 'English', 'PG-13', NULL, CURRENT_DATE - 14),
('10000000-0000-0000-0000-000000000002', 'Monsoon Letters',
 'Two strangers discover a decades-old story through letters carried across a rainy city.', 116, 'Hindi', 'U', NULL, CURRENT_DATE - 7),
('10000000-0000-0000-0000-000000000003', 'Midnight Express',
 'An overnight train journey takes an unexpected turn when a passenger disappears.', 104, 'English', 'PG-13', NULL, CURRENT_DATE - 3);

INSERT INTO theatres (id, name, city) VALUES
('20000000-0000-0000-0000-000000000001', 'Crescent Cinemas', 'Bengaluru');

INSERT INTO screens (id, theatre_id, name) VALUES
('30000000-0000-0000-0000-000000000001', '20000000-0000-0000-0000-000000000001', 'Screen 1');

INSERT INTO seats (id, screen_id, row_label, seat_number, seat_type)
SELECT ('40000000-0000-0000-0000-' || lpad((row_number() OVER (ORDER BY row_label, seat_number))::text, 12, '0'))::uuid,
       '30000000-0000-0000-0000-000000000001',
       row_label,
       seat_number,
       CASE WHEN row_label IN ('A', 'B') THEN 'PREMIUM' ELSE 'STANDARD' END
FROM (SELECT row_label, seat_number
      FROM unnest(ARRAY['A', 'B', 'C', 'D', 'E']::text[]) AS row_label
      CROSS JOIN generate_series(1, 8) AS seat_number) seat_grid;

INSERT INTO showtimes (id, movie_id, screen_id, starts_at, price_per_seat_paise) VALUES
('50000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000001',
 '30000000-0000-0000-0000-000000000001',
 (CURRENT_DATE + 1 + TIME '18:30') AT TIME ZONE 'Asia/Kolkata', 25000),
('50000000-0000-0000-0000-000000000002', '10000000-0000-0000-0000-000000000001',
 '30000000-0000-0000-0000-000000000001',
 (CURRENT_DATE + 2 + TIME '15:00') AT TIME ZONE 'Asia/Kolkata', 25000),
('50000000-0000-0000-0000-000000000003', '10000000-0000-0000-0000-000000000002',
 '30000000-0000-0000-0000-000000000001',
 (CURRENT_DATE + 1 + TIME '21:00') AT TIME ZONE 'Asia/Kolkata', 22000),
('50000000-0000-0000-0000-000000000004', '10000000-0000-0000-0000-000000000003',
 '30000000-0000-0000-0000-000000000001',
 (CURRENT_DATE + 3 + TIME '19:30') AT TIME ZONE 'Asia/Kolkata', 20000);
