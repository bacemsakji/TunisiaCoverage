# TunisiaCoverage — Java / Spring Boot

Système de vérification d'éligibilité réseau Fibre / 5G en Tunisie.  
Conversion complète du projet Python/Flask vers **Java 17 + Spring Boot 3**.

## Prérequis

- Java 17+
- Maven 3.8+

## Lancement

```bash
mvn spring-boot:run
```

Ouvrir : http://localhost:8080

La base de données `coverage.db` (SQLite) est créée et peuplée
automatiquement au premier lancement via `DatabaseInitializer`.

## Build JAR exécutable

```bash
mvn package
java -jar target/tunisiacoverage-1.0.0.jar
```

## Structure du projet

```
src/main/java/tn/tunisiacoverage/
├── TunisiaCoverageApplication.java   # Point d'entrée Spring Boot
├── DatabaseInitializer.java        # Auto-init BD (≡ init_db.py)
├── model/
│   ├── Coordonnees.java            # Value Object (Java record)
│   ├── Zone.java                   # Entity
│   ├── ZoneAvecDistance.java       # DTO
│   ├── Recherche.java              # Entity
│   └── ResultatCouverture.java     # DTO résultat
├── dao/
│   └── ZoneDAO.java                # Accès SQLite via JdbcTemplate
├── service/
│   ├── GeoService.java             # Géocodage + Haversine + Bounding box
│   ├── CouvertureService.java      # Logique de vérification couverture
│   └── StatService.java            # Statistiques globales + par région
└── controller/
    └── CouvertureController.java   # REST API (≡ app.py Flask)

src/main/resources/
├── application.properties          # Config Spring Boot + SQLite
└── static/
    └── index.html                  # UI 3 pages (inchangée)
```

## API

| Méthode | Route           | Description                          |
|---------|-----------------|--------------------------------------|
| POST    | `/api/verifier` | Vérifier couverture `{"adresse":"Tunis"}` |
| GET     | `/api/zones`    | Liste toutes les zones               |
| GET     | `/api/stats`    | Statistiques globales + par région   |

## Correspondance Python → Java

| Python                  | Java                              |
|-------------------------|-----------------------------------|
| `@dataclass(frozen=True)` | `record`                        |
| `@dataclass`            | classe avec getters               |
| Flask `@app.route`      | `@RestController` + `@GetMapping` |
| `sqlite3` context mgr   | `JdbcTemplate` (Spring)           |
| `lastrowid`             | `GeneratedKeyHolder`              |
| `contextmanager _conn()`| Connexion gérée par HikariCP      |
| `app.py` (DI manuel)    | `@Service` / `@Repository` (IoC)  |
| `init_db.py`            | `ApplicationRunner`               |
