# PLAN.md — Execution plan for the orchestrator

Read `AGENTS.md` first (rules, contracts, ownership). This file says **who does what, in which order, and how to verify**.

## 0. Team and models

| Agent | Job | Model (primary) | Fallback if gate fails twice |
|---|---|---|---|
| `orchestrator` | plan, delegate, run gates, commit | Big Pickle | DeepSeek V4.1 Flash |
| `backend-core` | pom, enums, entities, repositories, seeder | DeepSeek V4.1 Flash | Big Pickle |
| `service-dev` | services, DTOs, exceptions (all business rules) | DeepSeek V4.1 Flash | Big Pickle |
| `web-dev` | controllers, security, exception handler | DeepSeek V4.1 Flash | Big Pickle |
| `ui-dev` | Thymeleaf templates + CSS | MiMo-V2.6-Flash | DeepSeek V4.1 Flash |
| `test-dev` | tests + README | Nemotron 3.5 Lightning | MiMo-V2.6-Flash |
| `reviewer` | read-only audit vs SDD and anti-slop rules | Nemotron 3.5 Super VL | Big Pickle |

Unused on purpose: Seaglass Alpha, Tidepool Alpha, Iceman, Flint 40B, Beam, Hy4 flash (undocumented alpha models —
do not put them on the critical path; optional second-opinion reviewers only).

Rules of the run:
- Max **2 subagents in parallel**, only for tasks marked `∥`.
- One git commit per task: `phase-N: <task-id> <short description>`. Tag `phase-N-ok` after each gate.
- Gate failed → send the exact error to the same agent, max 2 retries, then switch to the fallback model.
- After every task the orchestrator runs: `git status` (only owned files changed?) and the anti-slop scan below.

### Anti-slop scan (run after every task)

```bash
grep -rniE "TODO|FIXME|System\.out|printStackTrace" src || echo "clean"
find src/main -name "Base*.java" -o -name "Abstract*.java" -o -name "Generic*.java"
grep -rn "Repository" src/main/java/com/ensam/gestionabsence/web || echo "no repo in controllers"
grep -rn "Manager" src/main/java/com/ensam/gestionabsence/web || echo "controllers use interfaces only"
grep -rLE "@Getter|@Setter|@Data" src/main/java/com/ensam/gestionabsence/dao/entities src/main/java/com/ensam/gestionabsence/dto || echo "Lombok used everywhere"
grep -rn "RequiredArgsConstructor" src || echo "no constructor injection (professor uses @Autowired)"
grep -rnE "findById\(.*\)\.get\(\)|return null;" src/main || echo "no reference bugs"
```
Any hit (or any file listed by the `-L` checks) = task rejected, sent back to its owner. Also verify that every
`XService` interface in `service/` has exactly one `XManager` implementing it, and that style matches `reference/` (`ProduitService` / `ProduitManager`).

---

## Phase 0 — Bootstrap (sequential)

Pre-requisite done by the human before starting: `reference/Spring-boot-the-complete-App/` (the cloned professor repo) and
`docs/Document_de_conception_Gestion_des_Absences.pdf` exist in the project root.

| Id | Agent | Task | Done when |
|---|---|---|---|
| P0-0 | backend-core | read `reference/` (Produit, ProduitRepository, ProduitService, ProduitManager, ProduitController, templates, application.properties) and write a 15-line `STYLE_NOTES.md` summarising the conventions to copy (annotations, injection, naming, layout usage); commit | file exists |
| P0-1 | backend-core | `pom.xml` copied from the professor's reference (AGENTS §1: Boot 3.2.3, Lombok with the jar exclusion, layout dialect, bootstrap webjar, h2 + mysql runtime) plus the 3 security dependencies, `GestionAbsenceApplication`, `application.properties` (like the reference: `server.port=8090`, MySQL `gestionabsences-db` with `createDatabaseIfNotExist=true`, `ddl-auto=update`, `spring.thymeleaf.cache=false`, multipart max 5MB, `app.upload-dir=uploads`), `.gitignore` (target, uploads, .idea) | `mvn -q -DskipTests compile` OK |

## Phase 1 — Domain (sequential)

| Id | Agent | Task | Done when |
|---|---|---|---|
| P1-1 | backend-core | 3 enums + 9 entities exactly as AGENTS §4 (unique constraints, LAZY, STRING enums) | compile OK |
| P1-2 | backend-core | 9 repositories (`@Transactional` like `ProduitRepository`; `Page<T>` + `Pageable` methods for the paginated lists of AGENTS §8). Needed queries: `UtilisateurRepository.findByEmail`, `EtudiantRepository` search by name/prenom/numeroInscription + classe filter, `AbsenceRepository` filters (classe, matiere, enseignant, etudiant, dates) + `existsByEtudiantIdAndSeanceId`, counts for statistics, `JustificatifRepository.findByAbsenceId`, `findByStatut` | compile OK |
| P1-3 | backend-core | `FileStorageConfig` (creates upload dir), `DataSeeder` (profile `dev`) | compile OK |
| P1-4 | test-dev | `src/test/resources/application.properties` (H2) + `ContextLoadsTest` | `mvn -q test` green → **GATE 1**, tag `phase-1-ok` |

## Phase 2 — Services and UI foundation (∥)

Step A — **P2-S1 ∥ P2-U1**

| Id | Agent | Task | Done when |
|---|---|---|---|
| P2-S1 | service-dev | exceptions (3), forms (`EtudiantForm`, `EnseignantForm`, `SeanceForm`, `JustificatifForm`), and for each of `AuthService`, `ClasseService`, `MatiereService`, `EtudiantService`, `EnseignantService`, `AffectationService`: the **`XService` interface + its `XManager`** | compile OK; RG01, RG03, RG05 (assignment part) covered |
| P2-U1 | ui-dev | `layout/template` (copy the approach of the reference `template.html` + `indexlayout.html`: Thymeleaf Layout Dialect, `layout:decorate="~{layout/template}"` and `layout:fragment="content"` in every page; Bootstrap from the webjar), `navbar` and `footer` fragments (menu by role via `sec:authorize`), `auth/login`, `error/403,404,500`, `static/css/style.css` | files exist; no `.java` touched |

Step B — **P2-S2 ∥ P3-W1**

| Id | Agent | Task | Done when |
|---|---|---|---|
| P2-S2 | service-dev | **`XService` interface + `XManager`** for `SeanceService`, `AbsenceService`, `JustificatifService`, `StatistiqueService` + 3 statistic DTOs | compile OK; RG04–RG12 covered |
| P3-W1 | web-dev | `SecurityConfig`, `WebConfig`, `AuthController`, `GlobalExceptionHandler`, admin controllers: `EtudiantController`, `EnseignantController`, `ClasseController`, `MatiereController`, `AffectationController` | compile OK |

Step C — **P3-W2 ∥ P3-U2**

| Id | Agent | Task | Done when |
|---|---|---|---|
| P3-W2 | web-dev | `DashboardController` (+ `/admin/absences`), `JustificatifAdminController`, `enseignant/*` (3 controllers), `etudiant/*` (2 controllers) | compile OK |
| P3-U2 | ui-dev | all `admin/*` templates incl. `*-form`, `etudiant-detail`, `justificatif-detail`, `absences` | view names + model attributes match AGENTS §8 |

Step D — **P3-U3 ∥ P4-T1**

| Id | Agent | Task | Done when |
|---|---|---|---|
| P3-U3 | ui-dev | all `enseignant/*` and `etudiant/*` templates | view names + attributes match AGENTS §8 |
| P4-T1 | test-dev | 8–12 rule tests (list in the agent prompt) | `mvn -q test` green → **GATE 2**, tag `phase-3-ok` |

## Phase 4 — Integration check (sequential)

| Id | Agent | Task | Done when |
|---|---|---|---|
| P4-T2 | test-dev | `PagesSmokeTest`: MockMvc + `@WithMockUser(roles=...)`, one GET per page of AGENTS §8 returns 200 (catches Thymeleaf errors); plus login redirect per role and 403 when a student calls `/admin/dashboard` | green |
| P4-R1 | reviewer | full audit: RG01–RG12, BF01–BF15, anti-slop, security, contract mismatches | numbered fix list produced |
| P4-F1 | owners | fix every item of the list, each by its owning agent | `mvn -q test` green |
| P4-R2 | reviewer | re-audit only the failed items | all PASS → **GATE 3**, tag `phase-4-ok` |

## Phase 5 — Delivery (sequential)

| Id | Agent | Task | Done when |
|---|---|---|---|
| P5-1 | orchestrator | with MySQL running: `mvn spring-boot:run -Dspring-boot.run.profiles=dev`, check log shows `Started GestionAbsenceApplication` and seeder ran | OK |
| P5-2 | test-dev | `README.md` in French (prerequisites, MySQL, run command, demo accounts, structure, modules) | file complete |
| P5-3 | orchestrator | final report to the user: what is built, what is not (stretch goals), the 3 demo accounts, the 10-step demo script below | delivered, tag `v1.0` |

### Demo script (matches SDD §3.6 scenario — used for P5-3 and the oral defense)
1. Login as admin → dashboard shows totals.
2. Admin creates a classe, a student, a teacher, a matière, and an affectation (teacher ↔ matière ↔ classe).
3. Login as teacher → creates a séance for that affectation.
4. Teacher opens the séance, ticks two absent students, validates.
5. Teacher tries to record the same student again → refused (RG07).
6. Login as the absent student → sees the absence as "non justifiée", submits a PDF justificatif.
7. Login as admin → opens the justificatif, accepts it.
8. Student sees the absence as "justifiée" and the status ACCEPTE.
9. Student tries to open `/admin/dashboard` → 403 page.
10. Admin dashboard statistics reflect everything.

## Stretch goals (only after Phase 5 is fully green, in this order)
1. Admin can create/cancel séances (BF08 for admin).
2. CSV export of absences from `/admin/absences`.

## Defense notes (copy into README "Choix de conception")
- Why `Affectation`: one teacher teaches several subjects in several classes (SDD §4.7 #2).
- Why `Seance`: an absence belongs to a real session, not just a date + subject (#3).
- Why `Justificatif` separate from `Absence`: administrative processing must not alter the absence event (#4).
- Why `Utilisateur` separate from `Etudiant/Enseignant`: authentication data is not duplicated (#1).
- Why security in services too: hiding buttons is not security (SDD remark RG10/RG11).
