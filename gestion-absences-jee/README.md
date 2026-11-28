# Gestion des Absences

Application web de gestion des absences pour l'ENSAM Casablanca. Elle permet de gérer les utilisateurs, les structures pédagogiques, les séances, les absences, les justificatifs et le suivi statistique selon les rôles administrateur, enseignant et étudiant.

## Stack technique

- **Spring Boot** 3.2.3
- **Java** 17
- **Thymeleaf** avec Layout Dialect
- **Spring Data JPA / Hibernate**
- **Spring Security**
- **Bootstrap 5** (WebJar)
- **Lombok**
- **H2** pour les tests
- **MySQL** pour l'exécution runtime

## Prérequis

- JDK 17+
- Maven
- MySQL ou MariaDB accessible sur `localhost:3306`
- Utilisateur de base de données : `root`
- Mot de passe : vide

Aucun conteneur Docker ni outil npm n'est requis.

## Base de données

- Base utilisée : `gestionabsences-db`
- La base est créée automatiquement grâce à `createDatabaseIfNotExist=true`
- Stratégie Hibernate : `spring.jpa.hibernate.ddl-auto=update`

## Build, tests et lancement

```bash
mvn -q -DskipTests compile
mvn -q test
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

> **Note MariaDB 11** : avec MariaDB 11, Hibernate 6.4 ne peut pas lire les métadonnées JDBC de manière fiable. Si le démarrage échoue avec `Unable to determine Dialect without JDBC metadata`, lancer avec `SPRING_JPA_DATABASE_PLATFORM=org.hibernate.dialect.MySQLDialect mvn spring-boot:run -Dspring-boot.run.profiles=dev`. MySQL 8 ne nécessite pas cette surcharge.

## Accès runtime

- URL : `http://localhost:8090/login`
- Port applicatif : `8090`

## Comptes de démonstration (profil `dev`)

Le seeder de développement crée les comptes suivants uniquement si le compte administrateur est absent :

| Rôle | Email | Mot de passe |
|---|---|---|
| Administrateur | `admin@ensam.ma` | `admin123` |
| Enseignant | `prof@ensam.ma` | `prof123` |
| Étudiant | `etudiant@ensam.ma` | `etudiant123` |

## Architecture

L'application suit une architecture en couches :

- `dao` : entités, enums et repositories Spring Data JPA.
- `service` : interfaces `XService` et implémentations `XManager`, contenant la logique métier.
- `web` : contrôleurs Spring MVC fins, déléguant la logique aux services.
- `dto` : formulaires/objets de transfert pour les entrées web.
- `resources/templates` : vues Thymeleaf.
- `config` : classes de configuration (sécurité, stockage fichiers, initialisation dev, etc.).

## Modules fonctionnels (BF01–BF15)

| Code | Fonction | Acteurs |
|---|---|---|
| BF01 | Authentification et accès sécurisé | Tous |
| BF02 | Gestion des comptes utilisateurs | Administrateur |
| BF03 | Gestion des étudiants | Administrateur |
| BF04 | Gestion des enseignants | Administrateur |
| BF05 | Gestion des classes | Administrateur |
| BF06 | Gestion des matières | Administrateur |
| BF07 | Affectation des enseignants | Administrateur |
| BF08 | Gestion des séances | Administrateur / Enseignant (partie admin en objectif ultérieur) |
| BF09 | Enregistrement des absences | Enseignant |
| BF10 | Modification des absences | Enseignant / Administrateur (partie admin non exposée par le contrat d'URL §8) |
| BF11 | Consultation des absences | Tous, selon droits |
| BF12 | Soumission des justificatifs | Étudiant |
| BF13 | Validation ou refus des justificatifs | Administrateur |
| BF14 | Consultation des statistiques | Administrateur / Enseignant |
| BF15 | Consultation de l'historique personnel | Étudiant |

## Règles métier (RG01–RG12)

| Code | Règle |
|---|---|
| RG01 | Chaque utilisateur possède un compte identifié de manière unique. |
| RG02 | Un utilisateur possède un rôle déterminant ses autorisations. |
| RG03 | Un étudiant appartient à une classe à une période donnée. |
| RG04 | Une séance concerne une seule classe et une seule matière. |
| RG05 | Une séance est encadrée par un enseignant affecté à la matière et à la classe concernées. |
| RG06 | Une absence doit obligatoirement être associée à un étudiant et à une séance. |
| RG07 | Un étudiant ne peut avoir qu'un seul enregistrement d'absence pour une même séance. |
| RG08 | Une absence possède un statut de justification (dérivé des justificatifs acceptés). |
| RG09 | Un justificatif soumis doit être validé ou refusé par un administrateur. |
| RG10 | Un étudiant ne peut consulter que ses propres absences. |
| RG11 | Un enseignant ne peut gérer que les séances relevant de ses affectations. |
| RG12 | Le nombre total d'absences est calculé à partir des absences enregistrées. |

## Choix de conception

- **Pourquoi `Affectation`** : un enseignant peut enseigner plusieurs matières dans plusieurs classes (SDD §4.7 #2).
- **Pourquoi `Seance`** : une absence appartient à une séance réelle, pas uniquement à une date et une matière (#3).
- **Pourquoi `Justificatif` séparé de `Absence`** : le traitement administratif ne doit pas altérer l'événement d'absence (#4).
- **Pourquoi `Utilisateur` séparé de `Etudiant/Enseignant`** : les données d'authentification ne sont pas dupliquées (#1).
- **Pourquoi la sécurité aussi dans les services** : masquer des boutons n'est pas une sécurité (remarque SDD RG10/RG11).

## Tests

La suite de tests comprend **58 tests**, incluant notamment :

- chargement du contexte Spring (`ContextLoadsTest`) ;
- règles métier ;
- sécurité ;
- statistiques ;
- vérifications de pages/redirections/403 via `PagesSmokeTest`.

Tags de jalons présents dans l'historique projet : `phase-0-ok`, `phase-1-ok`, `phase-3-ok`, `phase-4-ok`.

## Périmètre v1.0

- La gestion admin des séances (partie admin BF08) et l'export CSV sont des objectifs ultérieurs et ne sont pas inclus dans la v1.0.
- La gestion des séances côté enseignant est incluse.
- La modification/suppression d'absence côté admin (BF10 admin) n'est pas exposée par le contrat d'URL §8 ; la modification/suppression côté enseignant est implémentée.

## Gestion des fichiers justificatifs

- Répertoire d'upload : `app.upload-dir=uploads`
- Formats acceptés : PDF, PNG, JPG
- Taille maximale : 5 Mo
- Les fichiers sont renommés avec un UUID suivi de l'extension d'origine.
- Seul l'étudiant propriétaire du justificatif et les administrateurs peuvent télécharger le fichier.
