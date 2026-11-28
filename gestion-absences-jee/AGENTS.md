# AGENTS.md — Gestion des Absences (Projet JEE, ENSAM Casablanca)

Academic project. Goal: a clean, readable, defensible Spring Boot app that a student can
explain line by line in front of a jury. **Simple beats clever. Always.**

**Style reference (read-only): `reference/Spring-boot-the-complete-App/`** — the professor's example project.
Before writing any code, read `ProduitController`, `ProduitService`, `ProduitManager`, `ProduitRepository`, `Produit`,
`template.html`, `indexlayout.html`, `index.html`, `ajouterproduit.html` and `application.properties` there, and **copy its
conventions** (annotations, naming, injection style, how the layout template is used, how forms and redirects are written).
Never edit or copy business code from it; it is only the style model.

Source of truth for the business: `docs/Document_de_conception_Gestion_des_Absences.pdf` (the SDD).
If this file and the SDD disagree, the SDD wins. If something is missing, apply the
"Decisions" section below. Do not invent features.

---

## 1. Stack (fixed, do not change)

**Follow the professor's reference project** (`github.com/badrhr/Spring-boot-the-complete-App`). Its `pom.xml` uses:
Spring Boot parent **3.2.3**, Java 17, `spring-boot-starter-web`, `-thymeleaf`, `-data-jpa`, `-validation`, `-devtools` (runtime, optional),
**Lombok** (optional, excluded from the final jar in `spring-boot-maven-plugin`), `h2` (runtime), `mysql-connector-j` (runtime),
`org.webjars:bootstrap:5.3.3`, `nz.net.ultraq.thymeleaf:thymeleaf-layout-dialect`, `spring-boot-starter-test` (test).
Reuse that pom as the base. The only additions allowed are what the SDD requires for authentication:
`spring-boot-starter-security`, `thymeleaf-extras-springsecurity6`, `spring-security-test` (test).

- Architecture: classic **layered MVC** (see section 2b)
- Spring MVC + Thymeleaf (server-side pages only, **no REST/JSON API, no JavaScript framework**)
- Spring Data JPA / Hibernate, MySQL for the app (H2 for tests)
- UI: Bootstrap 5 from the webjar (`/webjars/bootstrap/5.3.3/...`) + **Thymeleaf Layout Dialect** (`layout:decorate`). No npm, no build step.
- Base package: `com.ensam.gestionabsence`

## 2. Anti-slop rules (the most important section)

1. **No MapStruct, no JWT, no Docker, no Flyway, no Swagger, no AOP, no reflection,
   no custom annotations, no event system, no caching, no async, no Optional chains.**
2. **Lombok is mandatory** (as in the professor's project).
   Entities: `@Getter @Setter @ToString @NoArgsConstructor @AllArgsConstructor`, exactly like `Produit`, with
   `@ToString.Exclude` on every relation field (a lazy proxy in `toString` breaks). Never `@Data` on entities.
   DTOs: `@Data` (+ `@NoArgsConstructor`). No `@Builder`, `@SneakyThrows`, `@Slf4j`.
   **Injection style = the professor's**: `@Autowired` on a private field typed with the **interface**
   (e.g. `@Autowired private EtudiantService etudiantManager;`), in controllers and in managers.
   No constructor injection, no `@RequiredArgsConstructor`.
3. **Business layer = the professor's `service` pattern**: an interface `XService` and its implementation `XManager`
   (annotated `@Service`, same package `service`), exactly like `ProduitService` / `ProduitManager`.
   Controllers depend on the **interface only**, never on the `Manager` class.
4. Repositories are interfaces extending `JpaRepository`, annotated `@Transactional` (`jakarta.transaction`) like `ProduitRepository`. No generic base classes (`BaseEntity`, `GenericService<T>`).
   Repeat a little code instead.
5. Prefer `for` loops over stream pipelines. A stream is allowed only if it is one line.
6. Methods stay under ~25 lines. One method = one job. Names are French or English but **consistent**
   (follow the SDD names for entities/fields; method names in French as in the contract below).
7. Comments: short, in French, only to point to a business rule (`// RG07 : un seul enregistrement par séance`).
   No Javadoc walls, no commented-out code, no `TODO`, no `lorem ipsum`.
8. Controllers: receive request → call ONE service method → put result in `Model` → return view name.
   **No business logic and no repository calls in controllers. No logic in templates beyond `th:if`/`th:each`.**
9. Simple CRUD entities (`Classe`, `Matiere`) are bound directly in forms with `@Valid` + validation annotations on the entity
    (`@NotEmpty`, `@Size`, `@Min`...), exactly like `Produit`. Every other input uses a DTO (`...Form`).
10. Derived query methods first (`findByEmail`). Use `@Query` (JPQL) only for filters and statistics.
    No native SQL.
11. Forms: `@Valid` + `BindingResult`. After a successful POST: **redirect** + flash message (Post/Redirect/Get).
12. Authorization is enforced in the **service layer** (RG10, RG11) in addition to URL rules in `SecurityConfig`.
13. Passwords: BCrypt only. Never log passwords, never return them to a view.
14. UI text in French. Same layout, same buttons, same table style on every page.
15. Every public service method that changes data is `@Transactional`.
16. Do not add dependencies beyond section 1. Do not create folders/packages that are not in section 3
    (you may add files inside existing folders).

## 2b. MVC layering (the professor's architecture: dao / service / web)

```
Browser ──► web (@Controller) ──► service: XService (interface) ──► XManager (@Service, @Transactional)
   ▲              │                                                      │
   │              ▼                                                      ▼
 View (Thymeleaf + layout dialect) ◄── Model (DTO / Entity)       dao.repositories (JpaRepository) ──► MySQL
```
- **Model** = `dao/entities` (+ `dto/` for forms and statistics). **View** = Thymeleaf templates. **Controller** = `web/`.
- **Business layer** = `service/` (interfaces + `XManager` implementations). **Data access** = `dao/repositories`.
- Dependencies only point downward: web → service interface → dao repository. Never skip a layer.
- Each layer has its own package; no class lives outside the package of its layer.

## 2c. Copy the style of the reference, NOT its bugs

Copy: `@Autowired` interface fields; `@Valid` + `BindingResult` then `return "form-view"` on errors; `redirect:` after success;
`Page<T>` + `PageRequest.of(page, taille)`; list controller reading `page` (default 0), `taille` (default 6), `search` (default "")
and filling `items`, `pages` (int[] of page numbers), `page`, `keyword`; Thymeleaf layout dialect page skeleton
(`layout:decorate`, `<section layout:fragment="content">`); Bootstrap `card` layout (header = navbar, body = content, footer);
search form on top of lists; pagination block `nav nav-pills` with `btn-primary` for the current page; Bootstrap webjar paths
`/webjars/bootstrap/5.3.3/...`; icon buttons for edit/delete; `application.properties` shape (port 8090, MySQL, root/empty password,
`ddl-auto=update`).

Do **not** copy these defects found in the reference:
- `repository.findById(id).get()` followed by a null check that can never fail → use `.orElseThrow(() -> new ResourceNotFoundException(...))`.
- a service method that `return null` or is never used (`getByKeyword`) → no dead methods, never return null.
- `System.out.println` in a controller.
- delete link with `onclick="confirm(...)"` (does not stop the request) and delete through GET → use a POST form with `onclick="return confirm('...')"`.
- wrong namespace `xmlns:th="http://www.thymeleaf.com"` → must be `http://www.thymeleaf.org`; duplicated `</table>`.
- `spring.web.resources.static-locations=classpath:/templates` → do **not** add it (it breaks `/css/**`).
- `@Id Integer` in the reference: this project uses `Long` as in the SDD.

## 3. Project layout (professor's package style `dao` / `service` / `web`, applied to the project tree from the docx)

```
gestion-absences-jee/
├── pom.xml                      (based on the professor's pom, see section 1)
├── README.md
├── reference/                   (professor's repo, read-only style model — do not edit)
├── docs/                        (the SDD PDF)
└── src/
    ├── main/
    │   ├── java/com/ensam/gestionabsence/
    │   │   ├── GestionAbsenceApplication.java
    │   │   ├── config/        SecurityConfig, WebConfig, FileStorageConfig  (+ DataSeeder, see Decisions)
    │   │   ├── dao/
    │   │   │   ├── enums/         Role, StatutSeance, StatutJustificatif
    │   │   │   ├── entities/      Utilisateur, Etudiant, Enseignant, Classe, Matiere,
    │   │   │   │                  Affectation, Seance, Absence, Justificatif
    │   │   │   └── repositories/  one repository per entity
    │   │   ├── dto/           formulaires et statistiques
    │   │   ├── service/        interfaces + implementations (professor's ProduitService / ProduitManager pattern):
    │   │   │                  AuthService/AuthManager, EtudiantService/EtudiantManager,
    │   │   │                  EnseignantService/EnseignantManager, ClasseService/ClasseManager,
    │   │   │                  MatiereService/MatiereManager, AffectationService/AffectationManager,
    │   │   │                  SeanceService/SeanceManager, AbsenceService/AbsenceManager,
    │   │   │                  JustificatifService/JustificatifManager, StatistiqueService/StatistiqueManager
    │   │   ├── web/
    │   │   │   ├── AuthController
    │   │   │   ├── admin/       Etudiant, Enseignant, Classe, Matiere, Affectation,
    │   │   │   │                JustificatifAdmin, Dashboard      (+ "Controller" suffix)
    │   │   │   ├── enseignant/  Seance, Absence, StatistiqueEnseignant
    │   │   │   └── etudiant/    MesAbsences, Justificatif
    │   │   └── exception/     GlobalExceptionHandler + business exceptions
    │   └── resources/
    │       ├── application.properties
    │       ├── static/        css, js, images
    │       └── templates/
    │           ├── layout/      template (the professor's template.html name), navbar, footer
    │           ├── auth/        login
    │           ├── admin/       etudiants, enseignants, classes, matieres, affectations,
    │           │                justificatifs, dashboard
    │           ├── enseignant/  seances, absences, statistiques
    │           ├── etudiant/    mes-absences, justificatifs
    │           └── error/       403, 404, 500
    └── test/java/com/ensam/gestionabsence/
```

## 4. Data model contract (from SDD §4 — do not rename)

| Entity | Fields (type) | Constraints |
|---|---|---|
| Utilisateur | id, nom, prenom, email, motDePasse (BCrypt hash), role (`Role`), actif (boolean) | email unique + not null |
| Etudiant | id, numeroInscription, dateInscription (LocalDate), utilisateur (OneToOne), classe (ManyToOne) | numeroInscription unique |
| Enseignant | id, matricule, specialite, utilisateur (OneToOne) | matricule unique |
| Classe | id, nom, niveau, filiere, anneeUniversitaire | nom + anneeUniversitaire not null |
| Matiere | id, code, nom, description, volumeHoraire (Integer) | code unique |
| Affectation | id, enseignant, classe, matiere (all ManyToOne) | unique (enseignant, classe, matiere) |
| Seance | id, dateSeance (LocalDate), heureDebut, heureFin (LocalTime), salle, statut (`StatutSeance`), affectation (ManyToOne) | heureFin > heureDebut |
| Absence | id, dateEnregistrement (LocalDateTime), duree (Integer, minutes), motif, etudiant, seance, enseignant (Enseignant who recorded) | **unique (etudiant_id, seance_id)** = RG07 |
| Justificatif | id, motif, cheminFichier, dateSoumission, statut (`StatutJustificatif`), commentaireAdmin, dateTraitement, absence (ManyToOne), administrateur (Utilisateur, nullable) | |

Enums: `Role {ADMIN, ENSEIGNANT, ETUDIANT}`, `StatutSeance {PROGRAMMEE, ANNULEE, TERMINEE}`,
`StatutJustificatif {EN_ATTENTE, ACCEPTE, REFUSE}`. Always `@Enumerated(EnumType.STRING)`.
Use `FetchType.LAZY` on ManyToOne. Relations are unidirectional unless a page really needs the other side.

## 5. Decisions on points the SDD leaves open (already settled, do not re-discuss)

- **Absence "justifiée" (RG08)** is *derived*: an absence is justified if at least one of its
  justificatifs has statut `ACCEPTE`. No extra column on `Absence`.
- **One active justificatif per absence**: a student may submit a new one only if none is `EN_ATTENTE` or `ACCEPTE`.
- **Duree** of an absence = minutes between `heureDebut` and `heureFin` of the séance (computed in `AbsenceService`);
  the teacher may edit it afterwards.
- **Hours of absence** (statistics) = sum of `duree` / 60, shown with one decimal.
- **"Taux d'absence élevé"** = student with **5 or more** non-justified absences (constant in `StatistiqueService`).
- **Deletion**: students/teachers are never deleted physically if they have data → use `actif=false` (SDD §4.6).
  Classe/Matiere/Affectation can be deleted only if unused, otherwise throw `BusinessRuleException`.
- **Account management (BF02)** = activate/deactivate buttons in the admin student and teacher pages. No separate "users" page.
- **Student account creation**: admin form creates `Utilisateur` + `Etudiant` together (initial password = numeroInscription, BCrypt-hashed).
  Same for teachers (initial password = matricule).
- **Justificatif file**: PDF/PNG/JPG, max 5 MB, stored in `uploads/` (folder from `app.upload-dir`), renamed `UUID + extension`.
  Only the owner student and admins can download it.
- **Added files (only deviations from the docx tree)**: the `dao/` + `service/` + `web/` package names (professor's style),
  `config/DataSeeder.java` (demo data, profile `dev`),
  `templates/admin/absences.html` served by `DashboardController` at `/admin/absences`, and extra `*-form.html` /
  `*-detail.html` templates inside existing template folders.
- **Admin séance management (BF08)** is a *stretch goal*: do it only after Phase 5 is fully green.

## 6. Business rules → where they are enforced

| Rule | Enforced in |
|---|---|
| RG01 unique account | unique email, `EtudiantService/EnseignantService.creer` checks before save |
| RG02 role → permissions | `SecurityConfig` URL rules + `Role` enum |
| RG03 student in a class | `Etudiant.classe` not null |
| RG04 session = 1 class + 1 subject | `Seance → Affectation` |
| RG05 teacher assigned to subject+class | `SeanceService.creer/modifier` checks the affectation belongs to the teacher |
| RG06 absence = student + session | not-null FKs |
| RG07 one absence per student/session | DB unique constraint **and** check in `AbsenceService.enregistrer` |
| RG08 justification status | derived (see Decisions) |
| RG09 admin validates/refuses | `JustificatifService.traiter` (only from `EN_ATTENTE`) |
| RG10 student sees only own absences | `AbsenceManager/JustificatifManager` filter by connected student |
| RG11 teacher manages only own sessions | `SeanceService/AbsenceService` check ownership → `AccesRefuseException` |
| RG12 total computed, not stored | `StatistiqueService` queries |

## 7. Service contract (agents building controllers rely on these exact signatures)

Each block below is an **interface** `XService` in `service/`; its implementation `XManager` (`@Service`) sits next to it in `service/`.
`email` always = the connected user's email (`Principal.getName()`); the controller passes it, the service checks rights.

```
AuthService         UserDetails loadUserByUsername(String email)        // implements UserDetailsService
                    Utilisateur trouverParEmail(String email)

EtudiantService     Page<Etudiant> rechercher(String keyword, Long classeId, int page, int taille)
                    Etudiant trouver(Long id)
                    void creer(EtudiantForm f)   void modifier(Long id, EtudiantForm f)
                    void basculerActif(Long id)

EnseignantService   Page<Enseignant> rechercher(String keyword, int page, int taille)
                    Enseignant trouver(Long id)
                    void creer(EnseignantForm f)   void modifier(Long id, EnseignantForm f)
                    void basculerActif(Long id)

ClasseService       List<Classe> lister()   Page<Classe> rechercher(String keyword, int page, int taille)
                    Classe trouver(Long id) void enregistrer(Classe c)   void supprimer(Long id)
MatiereService      List<Matiere> lister()  Page<Matiere> rechercher(String keyword, int page, int taille)
                    Matiere trouver(Long id) void enregistrer(Matiere m) void supprimer(Long id)

AffectationService  List<Affectation> lister()
                    List<Affectation> listerPourEnseignant(String email)
                    void creer(Long enseignantId, Long classeId, Long matiereId)   void supprimer(Long id)

SeanceService       List<Seance> listerPourEnseignant(String email)
                    Seance trouverPourEnseignant(Long id, String email)
                    void creer(String email, SeanceForm f)   void modifier(Long id, String email, SeanceForm f)
                    void annuler(Long id, String email)

AbsenceService      List<Etudiant> etudiantsDeLaSeance(Long seanceId, String email)
                    List<Long> idsDejaAbsents(Long seanceId)
                    void enregistrer(Long seanceId, List<Long> etudiantIds, String email)
                    void modifier(Long absenceId, Integer duree, String motif, String email)
                    void supprimer(Long absenceId, String email)
                    Page<Absence> listerPourEnseignant(String email, Long classeId, Long matiereId, LocalDate du, LocalDate au, int page, int taille)
                    Page<Absence> listerPourEtudiant(String email, Long matiereId, LocalDate du, LocalDate au, int page, int taille)
                    Page<Absence> listerToutes(Long classeId, Long matiereId, LocalDate du, LocalDate au, int page, int taille)
                    boolean estJustifiee(Absence a)

JustificatifService void soumettre(String email, JustificatifForm f)
                    List<Justificatif> listerPourEtudiant(String email)
                    List<Justificatif> listerPourAdmin(StatutJustificatif statutOuNull)
                    Justificatif trouver(Long id)
                    void traiter(Long id, boolean accepte, String commentaire, String adminEmail)
                    Resource chargerFichier(Long id, String email)

StatistiqueService  StatistiqueEtudiantDto  pourEtudiant(String email)    // total, heures, justifiees, nonJustifiees
                    StatistiqueEnseignantDto pourEnseignant(String email) // absences par classe, top étudiants absents
                    StatistiqueGlobaleDto   globales()                    // nb étudiants, nb absences, justifiées/non,
                                                                          // par classe, par matière, étudiants à taux élevé
```

## 8. URL & view contract (controllers and templates are built in parallel — match this table)

Conventions for model attributes: list pages → `items`; **paginated lists** (students, teachers, classes, matières, all three absence lists)
also get `pages` (int[]), `page`, `keyword` and read the request params `page` (0), `taille` (6), `search` (""), exactly like `indexpage` in the reference; form pages → `form` (+ `classes`, `matieres`, ... for dropdowns);
detail pages → `item`; flash messages → `message` (success) / `erreur` (error); filters echoed back as `keyword`, `classeId`, `matiereId`, `du`, `au`, `statut`.

| URL (method) | Controller | View | Model attributes |
|---|---|---|---|
| `/login` (GET) | AuthController | `auth/login` | — |
| `/` (GET) | AuthController | redirect by role | — |
| `/admin/dashboard` | DashboardController | `admin/dashboard` | `stats` (StatistiqueGlobaleDto) |
| `/admin/absences` | DashboardController | `admin/absences` | `items`, `classes`, `matieres`, filters |
| `/admin/etudiants` | EtudiantController | `admin/etudiants` | `items`, `classes`, `keyword`, `classeId` |
| `/admin/etudiants/nouveau` (GET/POST) · `/{id}/modifier` (GET/POST) · `/{id}/actif` (POST) | EtudiantController | `admin/etudiant-form` | `form`, `classes` |
| `/admin/etudiants/{id}` | EtudiantController | `admin/etudiant-detail` | `item`, `absences`, `stats` |
| `/admin/enseignants` (+ nouveau / modifier / actif, same pattern) | EnseignantController | `admin/enseignants`, `admin/enseignant-form` | `items`, `keyword`, `form` |
| `/admin/classes` (+ nouveau / modifier / supprimer POST) | ClasseController | `admin/classes`, `admin/classe-form` | `items`, `keyword`, `form` |
| `/admin/matieres` (same) | MatiereController | `admin/matieres`, `admin/matiere-form` | `items`, `keyword`, `form` |
| `/admin/affectations` (GET, POST creer, POST supprimer) | AffectationController | `admin/affectations` | `items`, `enseignants`, `classes`, `matieres` |
| `/admin/justificatifs` (filter `statut`) | JustificatifAdminController | `admin/justificatifs` | `items`, `statut` |
| `/admin/justificatifs/{id}` · `/{id}/decision` (POST) · `/{id}/fichier` | JustificatifAdminController | `admin/justificatif-detail` | `item` |
| `/enseignant/seances` · `/nouvelle` · `/{id}/modifier` · `/{id}/annuler` (POST) | SeanceController | `enseignant/seances`, `enseignant/seance-form` | `items`, `form`, `affectations` |
| `/enseignant/absences/seance/{seanceId}` (GET/POST) | AbsenceController | `enseignant/absence-saisie` | `seance`, `etudiants`, `dejaAbsents` |
| `/enseignant/absences` (history + filters) | AbsenceController | `enseignant/absences` | `items`, `classes`, `matieres`, filters |
| `/enseignant/absences/{id}/modifier` (GET/POST) · `/{id}/supprimer` (POST) | AbsenceController | `enseignant/absence-form` | `item`, `form` |
| `/enseignant/statistiques` | StatistiqueEnseignantController | `enseignant/statistiques` | `stats` |
| `/etudiant/mes-absences` (filters) | MesAbsencesController | `etudiant/mes-absences` | `items`, `stats`, `matieres`, filters |
| `/etudiant/justificatifs` | JustificatifController | `etudiant/justificatifs` | `items` |
| `/etudiant/justificatifs/nouveau?absenceId=` (GET/POST multipart) | JustificatifController | `etudiant/justificatif-form` | `form`, `absence` |
| `/etudiant/justificatifs/{id}/fichier` | JustificatifController | file download | — |
| `/403` `/404` `/500` | GlobalExceptionHandler | `error/403`, `error/404`, `error/500` | `message` |

`SecurityConfig`: `/login`, `/css/**`, `/js/**`, `/images/**` public; `/admin/**` → ADMIN; `/enseignant/**` → ENSEIGNANT;
`/etudiant/**` → ETUDIANT; everything else authenticated. Inactive account (`actif=false`) cannot log in.

## 9. File ownership (prevents merge conflicts between parallel agents)

| Agent | May create/edit | Must never touch |
|---|---|---|
| `backend-core` | `pom.xml`, `GestionAbsenceApplication`, `application.properties`, `STYLE_NOTES.md`, `dao/enums/`, `dao/entities/`, `dao/repositories/`, `config/FileStorageConfig`, `config/DataSeeder` | service, web, templates |
| `service-dev` | `service/`, `exception/` (except handler), `dto/` | dao, web, templates |
| `web-dev` | `web/`, `config/SecurityConfig`, `config/WebConfig`, `exception/GlobalExceptionHandler` | service, dao, templates |
| `ui-dev` | `resources/templates/`, `resources/static/` | any `.java` file |
| `test-dev` | `src/test/`, `README.md` | `src/main` |
| `reviewer` | nothing (read-only, reports only) | everything |

If an agent needs a change in a file it does not own, it writes the request in its final report; the orchestrator re-assigns it.

## 10. Definition of done (for every task)

1. `mvn -q -DskipTests compile` passes with **zero warnings about unused code you introduced**.
2. The code follows section 2. No file contains `TODO`, `System.out.println`, or commented-out code.
3. Only files owned by the agent were changed (`git status` check).
4. The agent ends with a **short report**: files created, rules covered (RGxx / BFxx), anything blocked.
