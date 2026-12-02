# Gestion-Projet-MarwenFray

API REST **Spring Boot** utilisée dans le cadre du module **DevOps**, avec un pipeline Jenkins d'intégration et de livraison continues (CI/CD).

---

## 📁 Structure du projet

```
Gestion-Projet-MarwenFray/
├── backend/              # API REST Spring Boot (Java 17, Maven)
│   ├── src/
│   │   ├── main/java/tn/esprit/backend/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   └── controller/
│   │   └── test/
│   ├── Dockerfile
│   └── pom.xml
├── Jenkinsfile           # Pipeline CI/CD
└── README.md
```

---

## 🧩 Modèle de données

L'application gère les projets d'une organisation composée d'entreprises, d'équipes et de projets.

| Entité | Description |
|---|---|
| `Entreprise` | Possède un nom et une adresse, regroupe plusieurs équipes |
| `Equipe` | Appartient à une entreprise, a un nom et une spécialité, travaille sur plusieurs projets |
| `Projet` | Sujet de travail partagé entre plusieurs équipes |
| `ProjetDetaille` | Détails techniques d'un projet : technologie, coût provisoire, date de début |

---

## ⚙️ Prérequis

| Outil | Version minimale | Vérification |
|---|---|---|
| Java JDK | 17 | `java -version` |
| MySQL | 8.0+ | `mysql --version` |

Maven est fourni par le wrapper `mvnw`.

---

## 🗄️ Configuration de la base de données

Les paramètres se trouvent dans `backend/src/main/resources/application.properties` :

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/test_db?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=root
spring.jpa.hibernate.ddl-auto=update
```

> La base `test_db` est créée automatiquement au premier démarrage.

MySQL ne sert qu'au lancement manuel. Les **tests** utilisent H2 en mémoire et le **déploiement Docker** utilise H2 dans un fichier conservé dans un volume.

---

## 🚀 Lancer le projet

```bash
cd backend
sh mvnw spring-boot:run
```

L'API démarre sur **http://localhost:8080**. Vérification : `http://localhost:8080/entreprise/all` doit retourner `[]` sur une base vide.

---

## 🔌 Endpoints REST disponibles

### Entreprise — `/entreprise`
| Méthode | URL | Description |
|---|---|---|
| GET | `/entreprise/all` | Lister toutes les entreprises |
| GET | `/entreprise/get/{id}` | Obtenir une entreprise par ID |
| POST | `/entreprise/add` | Ajouter une entreprise |
| PUT | `/entreprise/update` | Modifier une entreprise |
| DELETE | `/entreprise/delete/{id}` | Supprimer une entreprise |

### Equipe — `/equipe`
| Méthode | URL | Description |
|---|---|---|
| GET | `/equipe/all` | Lister toutes les équipes |
| GET | `/equipe/get/{id}` | Obtenir une équipe par ID |
| GET | `/equipe/by-entreprise/{entrepriseId}` | Lister les équipes d'une entreprise |
| POST | `/equipe/add` | Ajouter une équipe |
| PUT | `/equipe/update` | Modifier une équipe |
| DELETE | `/equipe/delete/{id}` | Supprimer une équipe |
| PUT | `/equipe/assign-entreprise/{equipeId}/{entrepriseId}` | Affecter une équipe à une entreprise |
| PUT | `/equipe/assign-projet/{equipeId}/{projetId}` | Affecter une équipe à un projet |

### Projet — `/projet`
| Méthode | URL | Description |
|---|---|---|
| GET | `/projet/all` | Lister tous les projets |
| GET | `/projet/get/{id}` | Obtenir un projet par ID |
| POST | `/projet/add` | Ajouter un projet |
| PUT | `/projet/update` | Modifier un projet |
| DELETE | `/projet/delete/{id}` | Supprimer un projet |

### Projet Détaillé — `/projet-detaille`
| Méthode | URL | Description |
|---|---|---|
| GET | `/projet-detaille/all` | Lister tous les projets détaillés |
| GET | `/projet-detaille/get/{id}` | Obtenir un projet détaillé par ID |
| GET | `/projet-detaille/by-projet/{projetId}` | Lister les détails d'un projet |
| POST | `/projet-detaille/add` | Ajouter un projet détaillé |
| PUT | `/projet-detaille/update` | Modifier un projet détaillé |
| DELETE | `/projet-detaille/delete/{id}` | Supprimer un projet détaillé |
| PUT | `/projet-detaille/assign-projet/{projetDetailleId}/{projetId}` | Affecter à un projet |

---

## 🔧 Intégration Jenkins (CI/CD)

```
Checkout → Build → Tests → Analyse SonarQube → Docker Build → Scan Trivy → Docker Push → Deploy
```

Le pipeline est décrit dans le [Jenkinsfile](Jenkinsfile).

---

## 🛠️ Stack technique

| Couche | Technologie |
|---|---|
| Backend | Spring Boot 4.1.0, Spring Data JPA, Spring Web MVC |
| Base de données | H2 (tests et Docker), MySQL (lancement manuel) |
| ORM | Hibernate |
| Utilitaires | Lombok |
| Build | Apache Maven |
| CI/CD | Jenkins, SonarQube, JaCoCo, Trivy |
| Conteneurisation | Docker |

---

## 👤 Auteur

Application d'origine : **ESPRIT — UP ASI** (dépôt `Alaa-Rami/DevOps-AppGestionDesProjets`).
