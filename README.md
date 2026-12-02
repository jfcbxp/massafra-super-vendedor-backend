# Massafra Super Vendedor Backend

## Configuration

Provide the following environment variables before starting the application:

- `REDIS_HOST` and `REDIS_PASSWORD`
- `MSSQLDB_HOST`, `MSSQLDB_DBNAME`, `MSSQLDB_USERNAME`, and `MSSQLDB_PASSWORD`
- `PASSWORD_HASH_SECRET` and `JWT_SIGNING_SECRET`
- `BASE_PROTHEUS_URL`, `BASE_PROTHEUS_USER`, and `BASE_PROTHEUS_PASS`

`JWT_SIGNING_SECRET` must contain at least 64 bytes for HS512 signing. Do not commit credentials or production secrets.

## Tests and package

Run the unit tests and build the application with:

```powershell
.\mvnw.cmd test
.\mvnw.cmd package
```
