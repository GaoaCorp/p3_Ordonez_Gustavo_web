// MicroInternships - JS común para la UI

document.addEventListener('DOMContentLoaded', function () {
    // Confirmar antes de eliminar
    document.querySelectorAll('.js-confirm-delete').forEach(function (btn) {
        btn.addEventListener('click', function (e) {
            var msg = btn.getAttribute('data-confirm') || '¿Estás seguro?';
            if (!confirm(msg)) {
                e.preventDefault();
                e.stopImmediatePropagation();
            }
        });
    });

    // Auto-cierre de alerts después de 5 segundos
    document.querySelectorAll('.alert-dismissible').forEach(function (alert) {
        setTimeout(function () {
            try {
                bootstrap.Alert.getOrCreateInstance(alert).close();
            } catch (e) { /* noop */ }
        }, 5000);
    });
});
