import { initWorkshops } from "./workshops.js";

// Observa cuándo el panel #workshops pasa de hidden a visible
// y monta el catálogo la primera vez que se muestra.
let mounted = false;

const workshopsPanel = document.getElementById("workshops");
if (workshopsPanel) {
    new MutationObserver(() => {
        if (!workshopsPanel.hidden && !mounted) {
            mounted = true;
            initWorkshops("workshops-content");
        }
    }).observe(workshopsPanel, { attributes: true, attributeFilter: ["hidden"] });
}
