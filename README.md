# CSCI320-Project
## Team Members
### Jodley Angrand - jsa6675
### Andrew Lerch - atl3255
### Zac Valdes - zv5881
### Anjali Vallabhaneni - ajv6262

## How to run:

Change `back-end/.env.example` to `back-end/.env` and fill in your PostgreSQL
credentials. The `.env` file is ignored by Git. Spring Boot loads it automatically
when started from the repository root or `back-end` directory.

This file uses Java properties syntax: do not quote values, and write literal
backslashes as `\\`. Existing environment variables override values in the file;
use a fresh terminal if you previously set database variables in PowerShell.

### Commmands 

#### First Terminal
ssh -N -L 5433:127.0.0.1:5432 [rit username]@starbug.cs.rit.edu

#### Second Terminal
mvn spring-boot:run


