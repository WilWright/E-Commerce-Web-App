INSERT INTO migrations (version)
VALUES ({{version}})
ON CONFLICT (version) DO NOTHING;