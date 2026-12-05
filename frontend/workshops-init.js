import { initWorkshops, refreshWorkshops } from "./workshops.js";
import { SESSION_EXPIRED_EVENT } from "./api.js";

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

// Resetear cuando el usuario cierra sesión (botón logout o token expirado).
// Así la próxima sesión vuelve a montar el catálogo con el rol correcto.
function resetCatalog() {
    mounted = false;
}

document.getElementById("logout-button")?.addEventListener("click", resetCatalog);
window.addEventListener(SESSION_EXPIRED_EVENT, resetCatalog);
