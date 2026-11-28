/* tables.js — Modale de confirmation pour les actions destructives */
(function () {
    'use strict';

    var modalEl = document.getElementById('confirmActionModal');
    var pendingForm = null;

    if (modalEl && window.bootstrap && bootstrap.Modal) {
        var modal = bootstrap.Modal.getOrCreateInstance(modalEl);
        var messageEl = modalEl.querySelector('[data-confirm-message]');
        var confirmBtn = modalEl.querySelector('[data-confirm-accept]');

        document.addEventListener('submit', function (event) {
            var form = event.target;
            if (!form || !form.matches('form[data-confirm]')) {
                return;
            }
            if (form.dataset.confirmed === 'true') {
                return;
            }
            event.preventDefault();
            pendingForm = form;
            if (messageEl) {
                messageEl.textContent = form.getAttribute('data-confirm') || 'Confirmer cette action ?';
            }
            modal.show();
        });

        if (confirmBtn) {
            confirmBtn.addEventListener('click', function () {
                if (pendingForm) {
                    pendingForm.dataset.confirmed = 'true';
                    var target = pendingForm;
                    pendingForm = null;
                    modal.hide();
                    target.submit();
                }
            });
        }
    }
}());
