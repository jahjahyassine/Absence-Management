# TODO — Gestion des Absences (orchestrateur)

Liste d'exécution tirée de `gestion-absences-jee/PLAN.md`. Chaque tâche est confiée à l'agent indiqué,
vérifiée par les gates, puis commitée séparément.

## Phase 0 — Bootstrap
- [x] P0-0 (backend-core) — `STYLE_NOTES.md` : conventions du projet professeur
- [x] P0-1 (backend-core) — `pom.xml`, application, `application.properties`, `.gitignore`

## Phase 1 — Domaine
- [x] P1-1 (backend-core) — 3 enums + 9 entités
- [x] P1-2 (backend-core) — 9 repositories + requêtes de recherche/statistiques
- [x] P1-3 (backend-core) — `FileStorageConfig` + `DataSeeder` (profil `dev`)
- [x] P1-4 (test-dev) — config H2 + `ContextLoadsTest` → **GATE 1** (`phase-1-ok`)

## Phase 2 / 3 — Services, web et UI
- [x] P2-S1 (service-dev) ∥ P2-U1 (ui-dev) — exceptions, formulaires, 6 services / layout + login + erreurs
- [x] P2-S2 (service-dev) ∥ P3-W1 (web-dev) — 4 services + DTO stats / sécurité + contrôleurs admin de base
- [x] P3-W2 (web-dev) ∥ P3-U2 (ui-dev) — contrôleurs restants / templates admin
- [x] P3-U3 (ui-dev) — templates enseignant + étudiant
- [x] P4-T1 (test-dev) — 8–12 tests métier → **GATE 2** (`phase-3-ok`)

## Phase 4 — Intégration
- [x] P4-T2 (test-dev) — `PagesSmokeTest` + redirections + 403
- [x] P4-R1 (reviewer) — audit complet RG/BF, anti-slop, sécurité, contrat
- [x] P4-F1 (owners) — corrections de la liste du reviewer
- [x] P4-R2 (reviewer) — ré-audit → **GATE 3** (`phase-4-ok`)

## Phase 5 — Livraison
- [x] P5-1 (orchestrator) — démarrage MySQL + profil `dev`, log `Started GestionAbsenceApplication`, seeder et smoke HTTP vérifiés
- [x] P5-2 (test-dev) — `README.md` en français
- [x] P5-3 (orchestrator) — rapport final (`RAPPORT_FINAL.md`), tag `v1.0`

## Hors périmètre (stretch goals, après Phase 5 verte)
- [ ] BF08 admin : créer/annuler une séance
- [ ] Export CSV des absences depuis `/admin/absences`
