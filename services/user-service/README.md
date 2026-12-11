# User Service

Owns user identity, credentials, authentication sessions, JWT issuance, and the customer account profile created during registration. These concerns currently share one service and database because registration writes them in one transaction.

## Local build

From the repository root run `./mvnw -f services/user-service/pom.xml clean package` (Windows: `mvnw.cmd`). Start the complete local setup with `docker compose -f infrastructure/docker-compose.yml up --build`.

Configuration is supplied through Spring environment variables. See `src/main/resources/application.properties` for supported variables and local defaults.
