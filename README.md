# SkillScout

SQL-first job market and skill gap analytics system using MySQL, Express and React.

**Development status:** Phase A1 schema draft. No seed data, API or UI yet. MySQL execution is pending.

## Database setup (Windows)

1. Install MySQL Server 8.0.16 or newer (8.4 recommended) and MySQL Workbench.
2. Connect to your local server with a schema-creation account. Run `SELECT VERSION();` to confirm the server version.
3. Open and execute `sql/01_create_database.sql`, then `sql/02_schema.sql` in Workbench. Use a fresh, dedicated `skillscout` schema; the second script is intentionally not rerunnable over existing tables.
4. Run `sql/verify_schema.sql`. Expect nine tables, all InnoDB, and the constraints listed in the data dictionary.

No reset or DROP commands are included. Do not run the schema script over an existing project database.

See [data dictionary](docs/data_dictionary.md) and [ER diagram](docs/er_diagram.png).

The data will be fictional. Matching and analytics will be implemented in SQL in later phases. Application status transitions and audit logging will be implemented using routines and a trigger in A5.
