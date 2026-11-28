/* app.js — petites interactions sans framework (DESIGN_BRIEF §1). */
/* Contrat HTML : [data-sidebar-toggle], #appSidebar, [data-nav-link],
   [data-absence-checkbox], [data-absence-count], [data-absence-uncheck]. */
(function () {
    'use strict';

    /* 1. Ouverture de la barre latérale sur les petits écrans. */
    var toggle = document.querySelector('[data-sidebar-toggle]');
    var sidebar = document.getElementById('appSidebar');
    if (toggle && sidebar) {
        var expanded = function (value) {
            toggle.setAttribute('aria-expanded', String(value));
        };
        toggle.addEventListener('click', function () {
            if (window.bootstrap && bootstrap.Offcanvas) {
                bootstrap.Offcanvas.getOrCreateInstance(sidebar).toggle();
            } else {
                sidebar.classList.toggle('show');
                expanded(sidebar.classList.contains('show'));
            }
        });
        sidebar.addEventListener('shown.bs.offcanvas', function () { expanded(true); });
        sidebar.addEventListener('hidden.bs.offcanvas', function () { expanded(false); });
    }

    /* 2. Lien de navigation actif déduit de l'URI courante. */
    var here = window.location.pathname.replace(/\/+$/, '') || '/';
    var best = null;
    Array.prototype.forEach.call(document.querySelectorAll('[data-nav-link]'), function (link) {
        var path = link.pathname.replace(/\/+$/, '') || '/';
        var match = path === here || (path !== '/' && here.indexOf(path + '/') === 0);
        if (match && (!best || path.length > best.path.length)) {
            best = { path: path, link: link };
        }
    });
    if (best) {
        best.link.classList.add('is-active');
        best.link.setAttribute('aria-current', 'page');
    }

    /* 3. Saisie des absences : compteur, décocher et état des cartes. */
    var boxes = Array.prototype.slice.call(document.querySelectorAll('[data-absence-checkbox]'));
    var counter = document.querySelector('[data-absence-count]');
    var uncheck = document.querySelector('[data-absence-uncheck]');
    var refresh = function () {
        var count = 0;
        boxes.forEach(function (box) {
            if (box.checked && !box.disabled) { count += 1; }
            var card = box.closest('.student-card');
            if (card) { card.classList.toggle('is-checked', box.checked); }
        });
        if (counter) { counter.textContent = String(count); }
        if (uncheck) { uncheck.disabled = count === 0; }
    };
    boxes.forEach(function (box) { box.addEventListener('change', refresh); });
    if (uncheck) {
        uncheck.addEventListener('click', function () {
            boxes.forEach(function (box) {
                if (!box.disabled) { box.checked = false; }
            });
            refresh();
        });
    }
    refresh();
}());
