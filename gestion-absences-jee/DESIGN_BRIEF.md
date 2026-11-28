# DESIGN_BRIEF.md — Frontend redesign (Gestion des Absences, ENSAM)

Goal: turn the current "default Bootstrap" pages into a **modern, calm, professional academic dashboard** that looks
designed, not generated. Think "school information system", not "admin template".
The design must still be simple enough to be explained in a JEE defense (Thymeleaf + Bootstrap 5 + one CSS file).

## 1. Hard constraints (never break)

- **Only touch**: `src/main/resources/templates/**`, `src/main/resources/static/**`, and (once) `pom.xml` to add Bootstrap Icons.
- **Never touch** any `.java` file, any URL, any `th:action` / `th:href` target, any `th:field` / `name` / `id` of form inputs,
  any model attribute name, any `layout:decorate` / `layout:fragment` name, any `sec:authorize` rule, any CSRF field.
  You may change HTML structure and CSS classes freely **around** these bindings.
- Stack stays: Thymeleaf + Layout Dialect + Bootstrap 5.3.3 webjar. No React/Vue/Tailwind/npm/build step.
  Vanilla JS only, in `static/js/app.js`, max ~80 lines, no libraries except Bootstrap's bundle.
- After every task: `mvn -q test` must stay green (the `PagesSmokeTest` catches broken templates).
- UI text stays in French. Keep the professor's template approach (`layout:decorate`, `<section layout:fragment="content">`).

## 2. Visual identity (colors come from the SDD document so the app and the report match)

CSS variables defined once in `static/css/theme.css`, mapped onto Bootstrap's variables (`--bs-primary`, etc.):

| Token | Value | Use |
|---|---|---|
| `--c-navy` | `#1E3A5F` | sidebar, headings, primary buttons |
| `--c-teal` | `#2A9D8F` | accents, active nav item, links, focus ring |
| `--c-orange` | `#E9A23B` | highlights, warnings, "en attente" |
| `--c-bg` | `#F4F7FA` | page background |
| `--c-surface` | `#FFFFFF` | cards, tables |
| `--c-border` | `#E3E8EF` | borders, table lines |
| `--c-text` | `#1B2A3B` | body text |
| `--c-muted` | `#6B7A8C` | secondary text |
| `--c-success` / `--c-danger` / `--c-info` | `#2E9E6B` / `#D64545` / `#3B82C4` | statuses |

Typography: **Inter** from Google Fonts (`<link>` in the layout), fallback `system-ui, "Segoe UI", sans-serif`
(app must still look fine offline). Base 15px, line-height 1.55, headings 600 weight, tabular numbers (`font-variant-numeric: tabular-nums`) in tables and stats.

Shape and depth: radius 12px on cards, 8px on inputs/buttons, 999px on badges; one soft shadow
`0 1px 2px rgba(16,24,40,.06), 0 4px 12px rgba(16,24,40,.06)`; no heavy borders, no gradients except the login hero.
Spacing scale: 4 / 8 / 12 / 16 / 24 / 32. Generous whitespace.

Icons: **Bootstrap Icons** (add webjar `org.webjars.npm:bootstrap-icons`, use the version that resolves; fallback: inline SVG).
One icon per nav item and per primary action. Icons never replace text on primary buttons.

## 3. Layout (`layout/template.html`, `layout/navbar.html`, `layout/footer.html`)

- **Left sidebar (260px, navy)** with logo block (text "ENSAM · Absences" + small mark), role label, nav items for the current role
  (via `sec:authorize`), active item highlighted in teal (use the request URI to mark it), logout at the bottom.
- **Top bar** (white, 64px): page title (`layout:fragment="title"` is NOT allowed to be renamed; add a plain `<h1 class="page-title">` in each page),
  user chip (initials circle + name + role badge).
- **Content area**: max-width 1200px, padding 24–32px, cards for every block.
- **Mobile (<992px)**: sidebar becomes a Bootstrap offcanvas opened by a hamburger button; tables scroll horizontally inside `.table-responsive`.
- Footer: slim, muted text, school name + year. No more big centered card footer.

## 4. Components (all defined in `static/css/components.css`, reused everywhere)

| Component | Spec |
|---|---|
| Page header | title (h1, 24px) + subtitle muted + primary action button on the right |
| Card | white, radius 12, soft shadow, header optional with bottom border |
| Stat card | icon in a tinted circle, big number (32px, 700), label muted, optional small delta line; used on the 3 dashboards |
| Table | no vertical lines, light header row (`#F8FAFC`, uppercase 12px muted), row hover tint, 14px cells, action column right-aligned with icon buttons + tooltips (`title`) |
| Status badges | pill badges: `ACCEPTE` green, `REFUSE` red, `EN_ATTENTE` orange, absence `Justifiée` green / `Non justifiée` red-soft, séance `PROGRAMMEE` blue / `ANNULEE` grey / `TERMINEE` green; tinted background + darker text, never saturated solid |
| Filter bar | one card row above tables: search input with icon, selects, date inputs, "Filtrer" primary + "Réinitialiser" ghost button |
| Pagination | rounded square buttons, current page filled navy, prev/next arrows, centered under the table |
| Forms | 2-column grid on desktop, labels above inputs, 44px inputs, teal focus ring, inline red error text under the field (`#fields.hasErrors`), required marker, buttons bottom-right (primary + ghost "Annuler") |
| Buttons | primary navy, secondary teal outline, ghost, danger soft; 40px height; icon + text |
| Flash messages | top of content, soft green / soft red, with icon and dismiss button |
| Empty state | centered icon + sentence + action button, used whenever `items` is empty |
| Delete | small danger icon button inside a **POST form** with `onclick="return confirm('…')"` (keep existing behavior) |

## 5. Page-specific direction

- **Login**: full-height split screen. Left 45%: navy→teal gradient panel with ENSAM name, one-sentence pitch, 3 icon bullets
  (Saisie rapide · Justificatifs en ligne · Suivi en temps réel). Right: white card with email, password, "Se connecter", error alert.
  Collapses to the form only on mobile.
- **Admin dashboard**: row of 4 stat cards (étudiants, absences, justifiées, non justifiées) → two cards side by side:
  "Répartition par classe" and "Répartition par matière" as **pure CSS horizontal bars** (`<div style="width: X%">`, width computed with Thymeleaf) →
  card "Étudiants à taux d'absence élevé" as a table with a red badge.
- **Teacher séances**: table with date/time block, class, subject, room, status badge, primary button "Saisir les absences".
- **Absence saisie** (most-used page): header card with the séance info (class, subject, date, time, room); below, a **grid of student cards**
  (initials avatar, name, numéro d'inscription, big checkbox "Absent"); checked cards turn soft red; sticky bottom action bar with counter
  "N absent(s) sélectionné(s)", "Tout décocher" and the primary "Enregistrer les absences". The counter and the toggle are vanilla JS
  in `app.js`; the checkbox `name`/`value` bindings must stay exactly as they are.
- **Student "Mes absences"**: 4 stat cards on top, filter bar, table with badge Justifiée / Non justifiée and a "Justifier" button only when allowed.
- **Justificatif detail (admin)**: two-column card (absence + student info | motif + file link + decision form with Accepter / Refuser buttons and comment textarea).
- **Error pages (403/404/500)**: centered large code, short friendly French sentence, button back to the home page.

## 6. Quality bar (the reviewer checks these)

1. Same layout, spacing, button styles and table style on **every** page (no page left in default Bootstrap look).
2. Contrast: text/background ≥ 4.5:1; focus ring visible on every input and button.
3. Works at 1440px, 1024px and 390px widths without horizontal page scroll.
4. No inline `style=` except the CSS-bar widths; no `!important`; no duplicate CSS rules; CSS files stay under ~600 lines each and commented by section.
5. No JavaScript framework, no console errors, no broken webjar/static links (404 in the log = fail).
6. Every list page has an empty state; every form shows validation errors under the fields.
7. `mvn -q test` green and demo script of PLAN.md still passes end to end.
