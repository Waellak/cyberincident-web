# CyberIncident Web
A local Spring Boot incident registry with a browser dashboard and JSON-file persistence. Java 25+ and Maven required.

Run from this directory:

```powershell
mvn clean package
mvn spring-boot:run
```

Open http://localhost:8080. Create, edit, resolve, search or delete incidents. Three sample incidents are provided. Changes are stored in `data/incidents.json` (ignored by Git). The REST API is at `/incidents`.

This is a local exam application, not a production SOC system. It has no authentication and should not be exposed publicly. Only use fictional data. Docker, GitHub Actions, security scanning and monitoring are intentionally left for the practical exam. For container persistence, mount a volume at the application's data directory. Stop any previous application using port 8080 before starting.
