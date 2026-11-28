# Rapport final — Gestion des Absences (v1.0)

Date : 28 novembre 2026

## 1. Ce qui est livré

Application web Spring Boot 3.2.3 / Java 17 pour l'ENSAM Casablanca, avec :

- **Thymeleaf + Layout Dialect** (pages serveur, Bootstrap 5 fourni par le webjar, aucun npm) ;
- **Spring Security** avec trois rôles : `ADMIN`, `ENSEIGNANT`, `ETUDIANT` ;
- **Spring Data JPA / Hibernate** avec MySQL pour le runtime et H2 pour les tests ;
- une architecture en couches respectant le modèle du professeur : `dao` (9 entités, 3 enums, 9 repositories), `service` (interfaces `XService` + `XManager`), `web` (contrôleurs fins), `dto` (formulaires et statistiques), `config` et `templates` ;
- les règles métier RG01–RG12 appliquées dans les services **et** dans la sécurité URL ;
- les fonctionnalités BF01–BF15 prévues au contrat, à l'exception des éléments explicitement repoussés en section 5.

Le projet contient également un seeder `dev` qui crée un jeu de données minimal (classe, matière, enseignant, étudiant, affectation, séance et absence) et les trois comptes de démonstration.

## 2. Comptes de démonstration (profil `dev`)

| Rôle | Email | Mot de passe | Redirection après connexion |
|---|---|---|---|
| Administrateur | `admin@ensam.ma` | `admin123` | `/admin/dashboard` |
| Enseignant | `prof@ensam.ma` | `prof123` | `/enseignant/seances` |
| Étudiant | `etudiant@ensam.ma` | `etudiant123` | `/etudiant/mes-absences` |

## 3. Lancement et vérification runtime

```bash
cd gestion-absences-jee
mvn -q -DskipTests compile
mvn -q test
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

Le projet utilise le pilote JDBC MariaDB et l'URL `jdbc:mariadb://...` : Hibernate lit correctement les métadonnées JDBC et résout le dialecte automatiquement. Aucune variable `SPRING_JPA_DATABASE_PLATFORM` n'est nécessaire. L'application écoute sur `http://localhost:8090/login`.

Vérification effectuée :

- log : `Started GestionAbsenceApplication in 4.4 seconds` ;
- base `gestionabsences-db` : 3 utilisateurs, 1 étudiant, 1 enseignant, 1 classe, 1 matière, 1 affectation, 1 séance et 1 absence créés par le seeder ;
- connexion HTTP effective pour les trois comptes (redirection vers la page d'accueil du rôle) ; le formulaire envoie le paramètre `username` attendu par Spring Security ;
- 29 pages GET contrôlées en HTTP avec une session réelle : 200 pour les pages autorisées, 403 pour un étudiant sur `/admin/dashboard` ;
- un défaut d'affichage détecté en runtime sur `/etudiant/mes-absences` (`!justificatifsActifs[a.id]` évaluait `!null` quand une absence n'avait pas de justificatif) a été corrigé dans `MesAbsencesController` (commit `98e79f8`) puis re-vérifié ;
- le pilote MySQL Connector/J interroge `INFORMATION_SCHEMA.KEYWORDS.RESERVED`, colonne absente de MariaDB 11 : le projet utilise désormais le pilote JDBC MariaDB, ce qui supprime l'erreur `Unknown column 'RESERVED'` et permet à Hibernate de résoudre le dialecte sans surcharge.

## 4. Démonstration en 10 étapes (scénario SDD §3.6)

1. Se connecter en admin (`admin@ensam.ma` / `admin123`) : le tableau de bord affiche les totaux.
2. Créer une classe, un étudiant, un enseignant, une matière et une affectation (enseignant ↔ matière ↔ classe). Le seeder `dev` fournit déjà un jeu équivalent.
3. Se connecter en enseignant (`prof@ensam.ma` / `prof123`) et créer une séance pour l'affectation.
4. Ouvrir la séance, cocher deux étudiants absents et valider.
5. Réessayer d'enregistrer le même étudiant sur la même séance : le refus RG07 est appliqué.
6. Se connecter avec l'étudiant absent (`etudiant@ensam.ma` / `etudiant123`) : l'absence apparaît « non justifiée » ; déposer un justificatif PDF.
7. Se reconnecter en admin, ouvrir le justificatif et l'accepter.
8. Revenir côté étudiant : l'absence apparaît « justifiée » et le justificatif au statut `ACCEPTE`.
9. Tenter d'ouvrir `/admin/dashboard` avec le compte étudiant : la page 403 s'affiche.
10. Revenir sur le tableau de bord admin : les statistiques reflètent les créations, l'absence et son justificatif.

## 5. Hors périmètre de la v1.0 (objectifs ultérieurs)

- La **partie admin de BF08** (créer/annuler une séance) n'est pas exposée ; la gestion des séances côté enseignant est incluse.
- L'**export CSV** des absences depuis `/admin/absences` n'est pas implémenté.
- La **modification/suppression d'absence côté admin** (BF10 admin) n'est pas exposée par le contrat d'URL §8 ; la modification/suppression côté enseignant est implémentée.

Ces éléments restent des stretch goals à traiter uniquement après la Phase 5 complètement verte.

## 6. Qualité et jalons

- `mvn -q test` : **58 tests verts** (`ContextLoadsTest`, `ReglesMetierTest`, `SecuriteMetierTest`, `StatistiqueTest`, `JustificatifMetierTest`, `P4F1RegressionTest`, `PagesSmokeTest`).
- Anti-slop : aucun `TODO`, `FIXME`, `System.out`, `printStackTrace`, constructeur injecté, appel repository dans un contrôleur ou référence de bug du projet professeur.
- Audit RG/BF : 12 points corrigés puis ré-audités, tous `PASS`.
- Tags : `phase-0-ok`, `phase-1-ok`, `phase-3-ok`, `phase-4-ok`, `v1.0` (pas de tag `phase-2-ok`, les phases 2/3 ayant été livrées en parallèle sous le tag `phase-3-ok`).
- Aucun push distant n'a été effectué.
