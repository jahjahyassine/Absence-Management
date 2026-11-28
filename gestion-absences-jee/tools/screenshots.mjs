// Install:
//   npm i -D playwright
//   npx playwright install chromium

import { chromium } from 'playwright';
import fs from 'node:fs/promises';
import path from 'node:path';

const BASE_URL = process.env.BASE_URL || 'http://localhost:8090';
const LABEL = process.argv[2];

if (!LABEL) {
  console.error('Usage: node tools/screenshots.mjs <label>');
  console.error('Example: node tools/screenshots.mjs before');
  process.exit(1);
}

const OUT_DIR = path.resolve('shots', LABEL);

const ACCOUNTS = {
  admin: { username: 'admin@ensam.ma', password: 'admin123', home: '/admin/dashboard' },
  teacher: { username: 'prof@ensam.ma', password: 'prof123', home: '/enseignant/seances' },
  student: { username: 'etudiant@ensam.ma', password: 'etudiant123', home: '/etudiant/mes-absences' },
};

const PAGES_1440 = [
  { role: 'public', route: '/login', name: 'login' },
  { role: 'public', route: '/403', name: '403' },
  { role: 'admin', route: '/admin/dashboard', name: 'admin-dashboard' },
  { role: 'admin', route: '/admin/absences', name: 'admin-absences' },
  { role: 'admin', route: '/admin/etudiants', name: 'admin-etudiants' },
  { role: 'admin', route: '/admin/etudiants/nouveau', name: 'admin-etudiants-nouveau' },
  { role: 'admin', route: '/admin/etudiants/1', name: 'admin-etudiants-1' },
  { role: 'admin', route: '/admin/etudiants/1/modifier', name: 'admin-etudiants-1-modifier' },
  { role: 'admin', route: '/admin/enseignants', name: 'admin-enseignants' },
  { role: 'admin', route: '/admin/enseignants/nouveau', name: 'admin-enseignants-nouveau' },
  { role: 'admin', route: '/admin/enseignants/1/modifier', name: 'admin-enseignants-1-modifier' },
  { role: 'admin', route: '/admin/classes', name: 'admin-classes' },
  { role: 'admin', route: '/admin/classes/nouveau', name: 'admin-classes-nouveau' },
  { role: 'admin', route: '/admin/classes/1/modifier', name: 'admin-classes-1-modifier' },
  { role: 'admin', route: '/admin/matieres', name: 'admin-matieres' },
  { role: 'admin', route: '/admin/matieres/nouveau', name: 'admin-matieres-nouveau' },
  { role: 'admin', route: '/admin/matieres/1/modifier', name: 'admin-matieres-1-modifier' },
  { role: 'admin', route: '/admin/affectations', name: 'admin-affectations' },
  { role: 'admin', route: '/admin/justificatifs', name: 'admin-justificatifs' },
  { role: 'teacher', route: '/enseignant/seances', name: 'teacher-seances' },
  { role: 'teacher', route: '/enseignant/seances/nouvelle', name: 'teacher-seances-nouvelle' },
  { role: 'teacher', route: '/enseignant/seances/1/modifier', name: 'teacher-seances-1-modifier' },
  { role: 'teacher', route: '/enseignant/absences/seance/1', name: 'teacher-absences-seance-1' },
  { role: 'teacher', route: '/enseignant/absences', name: 'teacher-absences' },
  { role: 'teacher', route: '/enseignant/absences/1/modifier', name: 'teacher-absences-1-modifier' },
  { role: 'teacher', route: '/enseignant/statistiques', name: 'teacher-statistiques' },
  { role: 'student', route: '/etudiant/mes-absences', name: 'student-mes-absences' },
  { role: 'student', route: '/etudiant/justificatifs', name: 'student-justificatifs' },
  { role: 'student', route: '/etudiant/justificatifs/nouveau?absenceId=1', name: 'student-justificatifs-nouveau' },
];

const PAGES_390 = [
  { role: 'public', route: '/login', name: 'login-mobile' },
  { role: 'admin', route: '/admin/dashboard', name: 'admin-dashboard-mobile' },
  { role: 'teacher', route: '/enseignant/absences/seance/1', name: 'teacher-absences-seance-1-mobile' },
];

async function ensureDir(dir) {
  await fs.mkdir(dir, { recursive: true });
}

async function login(context, account) {
  const page = await context.newPage();
  await page.goto(`${BASE_URL}/login`, { waitUntil: 'networkidle' });
  await page.fill('input[name="username"]', account.username);
  await page.fill('input[name="password"]', account.password);
  await Promise.all([
    page.waitForURL((url) => !url.pathname.endsWith('/login'), { timeout: 15000 }),
    page.click('button[type="submit"], input[type="submit"]'),
  ]);
  await page.waitForLoadState('networkidle').catch(() => {});
  await page.close();
}

async function capture(page, route, name, width) {
  const url = `${BASE_URL}${route}`;
  const file = path.join(OUT_DIR, `${name}-${width}.png`);
  try {
    await page.goto(url, { waitUntil: 'networkidle', timeout: 20000 });
    await page.waitForTimeout(300);
    await page.screenshot({ path: file, fullPage: true });
    console.log(`OK ${width}px ${route} -> ${path.relative(process.cwd(), file)}`);
    return { ok: true, file };
  } catch (err) {
    console.error(`FAIL ${width}px ${route}: ${err.message}`);
    try {
      await page.screenshot({ path: file, fullPage: true });
      console.error(`  saved partial screenshot: ${path.relative(process.cwd(), file)}`);
    } catch {
      // ignore secondary screenshot failure
    }
    return { ok: false, route, error: err.message };
  }
}

async function captureRole(browser, role, pages, width) {
  const context = await browser.newContext({ viewport: { width, height: 900 } });
  if (role !== 'public') {
    await login(context, ACCOUNTS[role]);
  }
  const page = await context.newPage();
  const results = [];
  for (const item of pages) {
    results.push(await capture(page, item.route, item.name, width));
  }
  await context.close();
  return results;
}

async function main() {
  await ensureDir(OUT_DIR);
  console.log(`Base URL: ${BASE_URL}`);
  console.log(`Output: ${OUT_DIR}`);

  let browser;
  try {
    browser = await chromium.launch({ headless: true });
  } catch (err) {
    const executablePath = process.env.CHROMIUM_PATH || '/usr/bin/chromium';
    console.warn(`Playwright browser unavailable, falling back to ${executablePath}`);
    browser = await chromium.launch({ executablePath, headless: true });
  }
  const allResults = [];

  const roles = ['public', 'admin', 'teacher', 'student'];
  for (const role of roles) {
    const pages = PAGES_1440.filter((p) => p.role === role);
    if (pages.length === 0) continue;
    console.log(`\n=== ${role} @ 1440px ===`);
    allResults.push(...await captureRole(browser, role, pages, 1440));
  }

  for (const role of roles) {
    const pages = PAGES_390.filter((p) => p.role === role);
    if (pages.length === 0) continue;
    console.log(`\n=== ${role} @ 390px ===`);
    allResults.push(...await captureRole(browser, role, pages, 390));
  }

  await browser.close();

  const ok = allResults.filter((r) => r.ok).length;
  const fail = allResults.filter((r) => !r.ok);
  console.log(`\nDone: ${ok}/${allResults.length} screenshots saved to ${OUT_DIR}`);
  if (fail.length > 0) {
    console.log('Failures:');
    for (const f of fail) {
      console.log(`- ${f.route}: ${f.error}`);
    }
    process.exitCode = 2;
  }
}

main().catch((err) => {
  console.error(err);
  process.exit(1);
});
