# REDESIGN_TODO — Gestion des Absences

Inventaire de tous les templates, vérifiés ligne par ligne contre `AGENTS.md` §8
(URL, vue, attributs de modèle). Le statut `todo` signifie que la page doit encore
être relookée. Les pages `golden` servent de modèle pour les autres.

## Phase R1 — Design system et pages golden

| Statut | Template | URL / rôle | Contrat AGENTS §8 (attributs clés) | Tâche |
|---|---|---|---|---|
| todo | `layout/template.html` | layout global | `layout:decorate`, fragments `content`/`title`, navbar + footer | R1-2 |
| todo | `layout/navbar.html` | fragment navbar | menu par rôle via `sec:authorize` | R1-2 |
| todo | `layout/footer.html` | fragment footer | nom école + année | R1-2 |
| todo | `auth/login.html` (golden) | `/login` | formulaire `username` + `password`, CSRF conservés | R1-3 |
| todo | `admin/dashboard.html` (golden) | `/admin/dashboard` | `stats` | R1-3 |
| todo | `admin/etudiants.html` (golden) | `/admin/etudiants` | `items`, `classes`, `keyword`, `classeId`, `pages`, `page` | R1-3 |
| todo | `admin/etudiant-form.html` (golden) | `/admin/etudiants/nouveau`, `/{id}/modifier` | `form`, `classes` | R1-3 |
| todo | `enseignant/absence-saisie.html` (golden) | `/enseignant/absences/seance/{seanceId}` | `seance`, `etudiants`, `dejaAbsents` | R1-3 |

## Phase R2-A — Admin et erreurs

| Statut | Template | URL / rôle | Contrat AGENTS §8 (attributs clés) | Tâche |
|---|---|---|---|---|
| todo | `admin/absences.html` | `/admin/absences` | `items`, `classes`, `matieres`, filtres | R2-A |
| todo | `admin/affectations.html` | `/admin/affectations` | `items`, `enseignants`, `classes`, `matieres` | R2-A |
| todo | `admin/classe-form.html` | `/admin/classes/nouveau`, `/{id}/modifier` | `form` | R2-A |
| todo | `admin/classes.html` | `/admin/classes` | `items`, `keyword`, `pages`, `page` | R2-A |
| todo | `admin/enseignant-form.html` | `/admin/enseignants/nouveau`, `/{id}/modifier` | `form` | R2-A |
| todo | `admin/enseignants.html` | `/admin/enseignants` | `items`, `keyword`, `pages`, `page` | R2-A |
| todo | `admin/etudiant-detail.html` | `/admin/etudiants/{id}` | `item`, `absences`, `stats` | R2-A |
| todo | `admin/justificatif-detail.html` | `/admin/justificatifs/{id}` | `item` | R2-A |
| todo | `admin/justificatifs.html` | `/admin/justificatifs` | `items`, `statut` | R2-A |
| todo | `admin/matiere-form.html` | `/admin/matieres/nouveau`, `/{id}/modifier` | `form` | R2-A |
| todo | `admin/matieres.html` | `/admin/matieres` | `items`, `keyword`, `pages`, `page` | R2-A |
| todo | `error/403.html` | `/403` | `message` | R2-A |
| todo | `error/404.html` | `/404` | `message` | R2-A |
| todo | `error/500.html` | `/500` | `message` | R2-A |

## Phase R2-B — Enseignant et étudiant

| Statut | Template | URL / rôle | Contrat AGENTS §8 (attributs clés) | Tâche |
|---|---|---|---|---|
| todo | `enseignant/absence-form.html` | `/enseignant/absences/{id}/modifier` | `item`, `form` | R2-B |
| todo | `enseignant/absences.html` | `/enseignant/absences` | `items`, `classes`, `matieres`, filtres | R2-B |
| todo | `enseignant/seance-form.html` | `/enseignant/seances/nouvelle`, `/{id}/modifier` | `form`, `affectations` | R2-B |
| todo | `enseignant/seances.html` | `/enseignant/seances` | `items` | R2-B |
| todo | `enseignant/statistiques.html` | `/enseignant/statistiques` | `stats` | R2-B |
| todo | `etudiant/justificatif-form.html` | `/etudiant/justificatifs/nouveau?absenceId=` | `form`, `absence` | R2-B |
| todo | `etudiant/justificatifs.html` | `/etudiant/justificatifs` | `items` | R2-B |
| todo | `etudiant/mes-absences.html` | `/etudiant/mes-absences` | `items`, `stats`, `matieres`, filtres, `justifiees`, `justificatifsActifs` | R2-B |

## Fichiers de design et outillage

| Statut | Fichier | Rôle | Tâche |
|---|---|---|---|
| todo | `pom.xml` | ajout unique du webjar Bootstrap Icons | R1-1 |
| todo | `static/css/theme.css` | tokens couleurs + variables Bootstrap + typographie | R1-1 |
| todo | `static/css/components.css` | composants DESIGN_BRIEF §4 | R1-1 |
| todo | `static/js/app.js` | offcanvas, lien actif, compteur absences | R1-1 |
| todo | `static/css/style.css` | feuille existante à aligner/simplifier sans casser les pages | R1-1 |
| todo | `tools/screenshots.mjs` | captures Playwright (baseline, golden, final) | R0-2 |

## Contrôles transverses à chaque page

- [ ] `layout:decorate="~{layout/template}"` présent.
- [ ] `<section layout:fragment="content">` conservé.
- [ ] Aucun `th:action`, `th:href`, `th:field`, `name`, `id`, `sec:authorize` ou champ CSRF modifié.
- [ ] Aucun attribut de modèle renommé ; `mvn -q test` vert.
- [ ] Texte français, empty state, badge de statut, boutons et table conformes à `components.css`.
