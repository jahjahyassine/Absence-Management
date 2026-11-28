/* app.js — Initialisation Lucide, saisie des absences et états de chargement */
(function () {
    'use strict';

    // 1. Initialisation des icônes Lucide
    if (window.lucide && typeof window.lucide.createIcons === 'function') {
        window.lucide.createIcons();
    }

    // 2. Saisie des absences (enseignant/absence-saisie)
    var boxes = Array.prototype.slice.call(document.querySelectorAll('[data-absence-checkbox]'));
    if (boxes.length > 0) {
        var counter = document.querySelector('[data-absence-count]');
        var uncheckBtn = document.querySelector('[data-absence-uncheck]');
        var selectAllBtn = document.querySelector('[data-absence-select-all]');
        var searchInput = document.querySelector('[data-student-filter]');

        var refresh = function () {
            var newSelected = 0;
            boxes.forEach(function (box) {
                if (box.checked && !box.disabled) {
                    newSelected += 1;
                }
                var card = box.closest('.student-card');
                if (card) {
                    card.classList.toggle('is-checked', box.checked);
                    if (box.disabled) {
                        card.classList.add('is-locked');
                    }
                }
            });
            if (counter) {
                counter.textContent = String(newSelected);
            }
            if (uncheckBtn) {
                uncheckBtn.disabled = newSelected === 0;
            }
        };

        boxes.forEach(function (box) {
            box.addEventListener('change', refresh);
        });

        if (uncheckBtn) {
            uncheckBtn.addEventListener('click', function () {
                boxes.forEach(function (box) {
                    if (!box.disabled) {
                        box.checked = false;
                    }
                });
                refresh();
            });
        }

        if (selectAllBtn) {
            selectAllBtn.addEventListener('click', function () {
                boxes.forEach(function (box) {
                    var card = box.closest('.student-card');
                    var visible = !card || card.style.display !== 'none';
                    if (!box.disabled && visible) {
                        box.checked = true;
                    }
                });
                refresh();
            });
        }

        if (searchInput) {
            searchInput.addEventListener('input', function () {
                var query = searchInput.value.trim().toLowerCase();
                boxes.forEach(function (box) {
                    var card = box.closest('.student-card');
                    if (!card) { return; }
                    var text = card.textContent.toLowerCase();
                    card.style.display = (!query || text.indexOf(query) !== -1) ? '' : 'none';
                });
            });
        }

        refresh();
    }

    // 3. État de chargement léger sur soumission des formulaires POST
    document.addEventListener('submit', function (event) {
        var form = event.target;
        if (!form || form.method.toLowerCase() !== 'post' || form.matches('[data-confirm]')) {
            return;
        }
        var submitBtn = form.querySelector('button[type="submit"]:not([name])');
        if (submitBtn && !submitBtn.disabled) {
            submitBtn.disabled = true;
        }
    });
}());
