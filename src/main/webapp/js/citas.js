"use strict";
document.querySelectorAll(".form-cancelar").forEach(formulario => {
    formulario.addEventListener("submit", evento => {
        if (!window.confirm("¿Deseas cancelar esta cita?")) evento.preventDefault();
    });
});
