# Gestion-Projet-oubeidallah

API REST **Spring Boot** (Java 17, Maven) du module **DevOps** (ESPRIT), livrée par un pipeline **Jenkins** CI/CD.

Auteur : **oubeidallah**

## Structure

```
.
├── backend/        # API Spring Boot (entity, repository, service, controller, dto, config)
│   ├── Dockerfile
│   └── pom.xml
├── Jenkinsfile     # Pipeline CI/CD
└── README.md
```

## Pipeline Jenkins

| Étape | Rôle |
|---|---|
| Checkout | Récupère le code depuis GitHub |
| Ensure Infrastructure | Démarre MySQL et SonarQube (conteneurs Docker) s il sont arrêtés |
| Build | `mvn clean package` |
| Tests | `mvn test` (rapports JUnit) |
| Analyse SonarQube | Analyse de la qualité du code (projet `appgestion`) |
| Quality Gate | Attend le verdict de SonarQube |
| Docker Build | Construit l image `oubeidallah/devops` |
| Docker Push | Publie l image sur Docker Hub |

Environnement : VM Vagrant, Jenkins (8080), SonarQube (9000), MySQL (3306).

## Corrections SonarQube

- `@RequestBody` utilise des DTO (`dto/`) au lieu des entités JPA.
- `@CrossOrigin("*")` remplacé par une configuration CORS limitée à une origine
  (`app.cors.allowed-origin`, par défaut `http://localhost:4200`).
- Doublon `backend/backend` supprimé (duplications : 58,1 % vers 0 %).
