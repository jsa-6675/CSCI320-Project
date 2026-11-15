# CSCI320-Project
## Team Members
### Jodley Angrand - jsa6675
### Andrew Lerch - atl3255
### Zac Valdes - zv5881
### Anjali Vallabhaneni - ajv6262
### Logan Larocque - lml3687ski

## How to run:

### Setup
Change `back-end/.env.example` to `back-end/.env` and fill in your PostgreSQL
credentials. The `.env` file is ignored by Git. Spring Boot loads it automatically
when started from the repository root or `back-end` directory.

This file uses Java properties syntax: do not quote values, and write literal
backslashes as `\\`. Existing environment variables override values in the file;
use a fresh terminal if you previously set database variables in PowerShell.

### Commmands
Open 2 terminals and `cd .\back-end\` into both. Then run the following commands

#### First Terminal
```powershell
ssh -N -L 5433:127.0.0.1:5432 [rit username]@starbug.cs.rit.edu
```

#### Second Terminal
```powershell
mvn spring-boot:run
```

#### Command-line frontend

With Java 17 or newer and Maven installed, run from the repository root:

```powershell
mvn -f front-end/pom.xml compile exec:java
```

Maven includes the Jackson dependency used to read the login response.


