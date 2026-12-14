USE skillscout;
SELECT VERSION() AS mysql_version;
SELECT table_name, engine FROM information_schema.tables
WHERE table_schema = 'skillscout' AND table_type = 'BASE TABLE'
ORDER BY table_name;
SELECT table_name, constraint_name, constraint_type
FROM information_schema.table_constraints
WHERE table_schema = 'skillscout'
ORDER BY table_name, constraint_type, constraint_name;
