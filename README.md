# RivalsScrimDB — Marvel Rivals Competitive Scrims & Telemetry

CS 166 Database Management Systems Final Project (University of California, Riverside)  
**Team Members:** Isaiah, Anthony, and Adam

---

## Project Structure

```text
Marvel-Rivals-Tournament-DB/
├── README.md                  # Setup, compilation, and execution instructions
├── compile.sh                 # Compiles src/EmbeddedSQL.java -> src/bin/EmbeddedSQL.class
├── run.sh                     # Launches the Java JDBC CLI application
├── lib/
│   └── pg73jdbc3.jar          # PostgreSQL JDBC driver
├── scripts/                   # Change to your port number for these scripts.
│   ├── startPostgreSQL.sh     # Initializes PGDATA/PGSOCKETS and starts PostgreSQL
│   ├── createPostgreDB.sh     # Creates the "Project" database
│   └── stopPostgreDB.sh       # Gracefully stops the PostgreSQL server
├── sql/
│   ├── create_tables.sql      # DDL for all 10 tables, constraints, and PL/pgSQL triggers
│   └── sampleData.sql         # Initial seed data + SERIAL sequence resets
└── src/
    ├── EmbeddedSQL.java       # Main Java JDBC console application
    └── bin/                   # Compiled Java bytecode (.class)
```

## Startup
```text
- printenv | grep PG to grab your port number
- chmod +x compile.sh run.sh scripts/*.sh
- source ./scripts/startPostgreSQL.sh
- source ./scripts/createPostgreDB.sh
- psql -h localhost -p $PGPORT Project < sql/create_tables.sql
- psql -h localhost -p $PGPORT Project < sql/sampleData.sql
- ./compile.sh
- ./run.sh
```