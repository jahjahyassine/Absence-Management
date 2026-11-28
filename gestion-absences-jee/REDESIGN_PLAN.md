# REDESIGN_PLAN.md — Frontend redesign run (read DESIGN_BRIEF.md and AGENTS.md first)

The application already works. This run changes **only the look**: templates, CSS, a little vanilla JS, and one dependency (Bootstrap Icons) in `pom.xml`.
Everything from `AGENTS.md` still applies (ownership, contracts, gates), except where `DESIGN_BRIEF.md` §1 says otherwise.

## Team for this run

| Agent | Job | Model | Fallback |
|---|---|---|---|
| `orchestrator` | plan, delegate, gates, commits | Big Pickle | DeepSeek V4.1 Flash |
| `designer` | design system + layout + the 3 "golden" pages | Big Pickle | DeepSeek V4.1 Flash |
| `ui-dev` (x2 in parallel, different folders) | apply the design system page by page | MiMo-V2.6-Flash | DeepSeek V4.1 Flash |
| `test-dev` | screenshot script, keep tests green | Nemotron 3.5 Lightning | MiMo-V2.6-Flash |
| `reviewer` | visual + code audit against the brief (vision model) | Nemotron 3.5 Super VL | Big Pickle |

Rules: max 2 subagents in parallel · one commit per task `redesign-N: <id> <description>` · gate failed → same agent, max 2 retries, then fallback model ·
`git tag redesign-N-ok` after each gate · never touch `.java` files (if a template needs a different model attribute, report it, do not change Java).

### Optional skill (recommended)
Install Anthropic's `frontend-design` skill for the **designer** agent (design-quality guidance: typography, spacing, avoiding generic looks):
```bash
git clone https://github.com/anthropics/skills /tmp/anthropic-skills
mkdir -p .opencode/skill
cp -r /tmp/anthropic-skills/skills/frontend-design .opencode/skill/frontend-design   # check the path inside the repo
```
`DESIGN_BRIEF.md` always wins over the skill when they disagree (stack and constraints are fixed).

---

## Phase R0 — Inventory and baseline (sequential)

| Id | Agent | Task | Done when |
|---|---|---|---|
| R0-1 | orchestrator | list every template in `templates/` (`find`), tick them against AGENTS §8 and write the list into `REDESIGN_TODO.md` with status `todo` | file committed |
| R0-2 | test-dev | `tools/screenshots.mjs` (Playwright, Chromium): runs against `http://localhost:8090`, logs in with the 3 demo accounts found in `DataSeeder`, saves a full-page PNG of every page of AGENTS §8 at 1440px (+ login, dashboard and absence-saisie at 390px) to `shots/<label>/`. Usage: `node tools/screenshots.mjs before`. Document the install (`npm i -D playwright && npx playwright install chromium`) in 3 lines at the top of the file. If Playwright cannot be installed, say so and skip: reviews become code-only | `shots/before/` filled (or skip noted) |

The human starts the app (`mvn spring-boot:run -Dspring-boot.run.profiles=dev`) before R0-2 and keeps it running; Thymeleaf cache is off, so template edits show on refresh.

## Phase R1 — Design system and golden pages (sequential, designer)

| Id | Agent | Task | Done when |
|---|---|---|---|
| R1-1 | designer | `pom.xml`: add the Bootstrap Icons webjar (verify it resolves with `mvn -q compile`); create `static/css/theme.css` (tokens + Bootstrap variable overrides + typography), `static/css/components.css` (all components of DESIGN_BRIEF §4), `static/js/app.js` (sidebar offcanvas toggle, active-link marking, absence counter / "tout décocher") | files exist, `mvn -q compile` OK |
| R1-2 | designer | `layout/template.html` (sidebar + topbar + content + footer), `layout/navbar.html` (sidebar menu per role), `layout/footer.html` | `mvn -q test` green |
| R1-3 | designer | **golden pages**: `auth/login.html`, `admin/dashboard.html`, `admin/etudiants.html` + `admin/etudiant-form.html` (list + filter bar + pagination + form pattern), `enseignant/absence-saisie.html` | `mvn -q test` green |
| R1-4 | test-dev | run `node tools/screenshots.mjs after-r1` | PNGs of golden pages |
| R1-5 | reviewer | look at the golden screenshots (or read the HTML if no screenshots) and audit against DESIGN_BRIEF §3–§6. Output: numbered fixes | fix list |
| R1-6 | designer | apply the fixes → **GATE R1** (tests green, reviewer says "pattern approved"), tag `redesign-1-ok` | approved |

Nothing in Phase R2 starts before GATE R1: the golden pages are the model every other page copies.

## Phase R2 — Apply to all remaining pages (two ui-dev in parallel)

Each ui-dev must first read the golden pages and `components.css`, then reuse the same classes. **No new CSS rules** unless a component is truly missing: in that case the ui-dev reports it and the designer adds it.

| Id | Agent | Folders owned | Pages |
|---|---|---|---|
| R2-A | ui-dev #1 | `templates/admin/` (except the golden ones), `templates/error/` | enseignants(+form), classes(+form), matieres(+form), affectations, justificatifs, justificatif-detail, etudiant-detail, absences, 403/404/500 |
| R2-B | ui-dev #2 | `templates/enseignant/` (except absence-saisie), `templates/etudiant/` | seances(+form), absences, absence-form, statistiques, mes-absences, justificatifs, justificatif-form |

Gate per task: `mvn -q test` green + `grep -rn "style=" src/main/resources/templates` shows only CSS-bar widths + each page uses `layout:decorate`. Tag `redesign-2-ok` when both are done.

## Phase R3 — Polish and verification (sequential)

| Id | Agent | Task | Done when |
|---|---|---|---|
| R3-1 | test-dev | `node tools/screenshots.mjs final` | all pages captured |
| R3-2 | reviewer | audit every screenshot / template against DESIGN_BRIEF §6 (the 7 quality points) and check consistency between pages (spacing, buttons, tables, badges, empty states, forms) | numbered fix list tagged by owner |
| R3-3 | owners | fix every item (designer: CSS/layout; ui-dev: page-level) | list closed |
| R3-4 | reviewer | re-audit failed items only | all PASS → **GATE R3** |
| R3-5 | orchestrator | run the 10-step demo script of PLAN.md by hand-check list (tests + smoke), write the final report (what changed, how to view, known limits), tag `redesign-v1` | delivered |

## Stretch (only after GATE R3)
1. Dark mode toggle (CSS variables + `data-bs-theme`).
2. Print stylesheet for the student absence history.
3. Subtle page-load and hover transitions (CSS only, respect `prefers-reduced-motion`).
