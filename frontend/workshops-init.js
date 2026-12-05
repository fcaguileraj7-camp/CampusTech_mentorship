import { initWorkshops, refreshWorkshops } from "./workshops.js";

let mounted = false;

const workshopsPanel = document.getElementById("workshops");
if (workshopsPanel) {
    new MutationObserver(() => {
        if (workshopsPanel.hidden) return;
        if (!mounted) {
            mounted = true;
            initWorkshops("workshops-content");
        } else {
            refreshWorkshops();
        }
    }).observe(workshopsPanel, { attributes: true, attributeFilter: ["hidden"] });
}

// Al cerrar sesión (o cambiar de cuenta) el panel se oculta y la sesión se borra.
// Reseteamos mounted para que la próxima sesión vuelva a montar el catálogo limpio.
window.addEventListener("storage", (event) => {
    if (event.key === "campustech.session" && !event.newValue) {
        mounted = false;
    }
});
