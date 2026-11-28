/* sidebar.js — Navigation active et panneau mobile */
(function () {
    'use strict';

    var toggle = document.querySelector('[data-sidebar-toggle]');
    var sidebar = document.getElementById('appSidebar');

    if (toggle && sidebar) {
        var setExpanded = function (value) {
            toggle.setAttribute('aria-expanded', String(value));
        };

        toggle.addEventListener('click', function () {
            if (window.bootstrap && bootstrap.Offcanvas) {
                bootstrap.Offcanvas.getOrCreateInstance(sidebar).toggle();
            } else {
                sidebar.classList.toggle('show');
                setExpanded(sidebar.classList.contains('show'));
            }
        });

        sidebar.addEventListener('shown.bs.offcanvas', function () { setExpanded(true); });
        sidebar.addEventListener('hidden.bs.offcanvas', function () { setExpanded(false); });
    }

    // Lien actif basé sur l'URL courante (correspondance la plus longue)
    var here = window.location.pathname.replace(/\/+$/, '') || '/';
    var best = null;
    var links = document.querySelectorAll('[data-nav-link]');
    Array.prototype.forEach.call(links, function (link) {
        var path = (link.pathname || '').replace(/\/+$/, '') || '/';
        var match = path === here || (path !== '/' && here.indexOf(path + '/') === 0);
        if (match && (!best || path.length > best.path.length)) {
            best = { path: path, link: link };
        }
    });

    if (best) {
        best.link.classList.add('is-active');
        best.link.setAttribute('aria-current', 'page');
    }
}());
