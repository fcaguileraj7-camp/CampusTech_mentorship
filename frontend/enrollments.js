import { ApiError, apiRequest } from "./api.js";
import { readSession, SESSION_CHANGED_EVENT } from "./session.js";

export const ENROLLMENT_CHANGED_EVENT = "campustech:enrollment-changed";

const statusLabels = {
    PROGRAMADO: "Programado",
    EN_CURSO: "En curso",
    FINALIZADO: "Finalizado",
    CANCELADO: "Cancelado",
};

const enrollmentsContent = document.getElementById("enrollments-content");
const workshopsContent = document.getElementById("workshops-content");

let myEnrollments = [];
// Cupos y estado de cada taller, tal como los devuelve la API (id -> { availableSpots, status }).
let workshopsById = new Map();
let feedbackTimer;

function escapeHtml(value) {
    return String(value).replace(/[&<>"']/g, (character) => ({
        "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;",
    })[character]);
}

function formatDate(iso) {
    return new Date(iso).toLocaleString("es-CO", { dateStyle: "medium", timeStyle: "short" });
}

function request(path, options = {}) {
    return apiRequest(path, { ...options, token: readSession()?.token });
}

// ── Mensajes ────────────────────────────────────────────────────────────────

function ensureFeedback() {
    let feedback = document.getElementById("enrollment-feedback");
    if (!feedback) {
        feedback = document.createElement("p");
        feedback.id = "enrollment-feedback";
        feedback.setAttribute("role", "status");
        feedback.hidden = true;
        document.getElementById("session-view").prepend(feedback);
    }
    return feedback;
}

function showFeedback(message, isError = false) {
    const feedback = ensureFeedback();
    feedback.textContent = message;
    feedback.className = isError ? "form-error" : "form-success";
    feedback.hidden = false;
    clearTimeout(feedbackTimer);
    feedbackTimer = setTimeout(() => { feedback.hidden = true; }, 6000);
}

function errorMessage(error) {
    return error instanceof ApiError ? error.message : "No se pudo completar la acción. Inténtalo de nuevo.";
}

// ── Mis inscripciones ───────────────────────────────────────────────────────

function renderMyEnrollments() {
    if (!enrollmentsContent) {
        return;
    }
    if (myEnrollments.length === 0) {
        enrollmentsContent.innerHTML = `<p class="enrollments__empty">Aún no te has inscrito en ningún taller.</p>`;
        return;
    }
    enrollmentsContent.innerHTML = `<ul class="enrollment-list">${myEnrollments.map((enrollment) => {
        const { workshop } = enrollment;
        const canCancel = workshop.status === "PROGRAMADO";
        return `
        <li class="enrollment-item">
            <div>
                <strong>${escapeHtml(workshop.title)}</strong>
                <p>Fecha del taller: ${formatDate(workshop.scheduledAt)}</p>
                <p>Inscrito el: ${formatDate(enrollment.enrolledAt)}</p>
                <p>Estado: ${escapeHtml(statusLabels[workshop.status] ?? workshop.status)}</p>
            </div>
            ${canCancel
                ? `<button type="button" class="secondary-button" data-enrollment-action="cancel" data-workshop-id="${workshop.id}">Cancelar inscripción</button>`
                : ""}
        </li>`;
    }).join("")}</ul>`;
}

export async function loadMyEnrollments() {
    const session = readSession();
    if (session === null) {
        resetState();
        return;
    }
    try {
        const [workshops, enrollments] = await Promise.all([
            request("/api/workshops"),
            session.role === "USER" ? request("/api/enrollments/my") : [],
        ]);
        // Si la sesión cambió mientras se pedían los datos, esta respuesta ya no sirve.
        if (readSession()?.token !== session.token) {
            return;
        }
        workshopsById = new Map(workshops.map((workshop) => [String(workshop.id), workshop]));
        myEnrollments = enrollments;
    } catch (error) {
        showFeedback(errorMessage(error), true);
        return;
    }
    renderMyEnrollments();
    decorateCards();
}

function resetState() {
    myEnrollments = [];
    workshopsById = new Map();
    if (enrollmentsContent) {
        enrollmentsContent.innerHTML = "";
    }
    const feedback = document.getElementById("enrollment-feedback");
    if (feedback) {
        feedback.hidden = true;
    }
    document.getElementById("attendees-dialog")?.close();
    decorateCards();
}

// ── Inscribirme / Cancelar ──────────────────────────────────────────────────

async function changeEnrollment(workshopId, action, button) {
    button.disabled = true;
    try {
        if (action === "enroll") {
            await request(`/api/workshops/${workshopId}/enroll`, { method: "POST" });
            showFeedback("Quedaste inscrito en el taller.");
        } else {
            await request(`/api/workshops/${workshopId}/enroll`, { method: "DELETE" });
            showFeedback("Tu inscripción fue cancelada y el cupo quedó libre.");
        }
    } catch (error) {
        showFeedback(errorMessage(error), true);
    } finally {
        button.disabled = false;
    }
    await loadMyEnrollments();
    refreshCatalog();
}

// Avisa al catálogo para que vuelva a pedir los talleres y muestre los cupos al día.
function refreshCatalog() {
    window.dispatchEvent(new CustomEvent(ENROLLMENT_CHANGED_EVENT));
    document.getElementById("btn-filter")?.click();
}

// ── Listado de asistentes (ADMIN) ───────────────────────────────────────────

function ensureAttendeesDialog() {
    let dialog = document.getElementById("attendees-dialog");
    if (!dialog) {
        dialog = document.createElement("dialog");
        dialog.id = "attendees-dialog";
        dialog.setAttribute("aria-labelledby", "attendees-title");
        dialog.innerHTML = `
            <h3 id="attendees-title">Asistentes</h3>
            <div id="attendees-body"></div>
            <button type="button" class="secondary-button" data-enrollment-action="close-attendees">Cerrar</button>`;
        document.body.append(dialog);
    }
    return dialog;
}

async function showAttendees(workshopId) {
    try {
        const attendees = await request(`/api/workshops/${workshopId}/enrollments`);
        const dialog = ensureAttendeesDialog();
        dialog.querySelector("#attendees-body").innerHTML = attendees.length === 0
            ? `<p>Este taller aún no tiene inscritos.</p>`
            : `<table class="attendees-table">
                <thead><tr><th>Nombre</th><th>Correo electrónico</th><th>Inscrito el</th></tr></thead>
                <tbody>${attendees.map((attendee) => `
                    <tr>
                        <td>${escapeHtml(attendee.name)}</td>
                        <td>${escapeHtml(attendee.email)}</td>
                        <td>${formatDate(attendee.enrolledAt)}</td>
                    </tr>`).join("")}
                </tbody></table>`;
        dialog.showModal();
    } catch (error) {
        showFeedback(errorMessage(error), true);
    }
}

// ── Botones dentro de las tarjetas del catálogo ─────────────────────────────

function decorateCards() {
    const role = readSession()?.role;
    for (const card of workshopsContent?.querySelectorAll(".workshop-card[data-id]") ?? []) {
        const actions = card.querySelector(".workshop-card__actions");
        if (!actions) {
            continue;
        }
        actions.querySelectorAll("[data-enrollment-action]").forEach((button) => button.remove());

        const workshopId = card.dataset.id;
        const workshop = workshopsById.get(workshopId);
        const enrolled = myEnrollments.some((enrollment) => String(enrollment.workshop.id) === workshopId);
        const scheduled = workshop?.status === "PROGRAMADO";
        const buttons = [];

        if (role === "USER" && scheduled) {
            if (enrolled) {
                buttons.push(`<button type="button" class="secondary-button" data-enrollment-action="cancel" data-workshop-id="${workshopId}">Cancelar inscripción</button>`);
            } else if (workshop.availableSpots > 0) {
                buttons.push(`<button type="button" data-enrollment-action="enroll" data-workshop-id="${workshopId}">Inscribirme</button>`);
            } else {
                buttons.push(`<button type="button" disabled data-enrollment-action="full">Sin cupos</button>`);
            }
        }
        if (role === "ADMIN") {
            buttons.push(`<button type="button" class="secondary-button" data-enrollment-action="attendees" data-workshop-id="${workshopId}">Ver asistentes</button>`);
        }
        actions.insertAdjacentHTML("beforeend", buttons.join(""));
    }
}

document.addEventListener("click", (event) => {
    const button = event.target.closest("[data-enrollment-action]");
    if (!button) {
        return;
    }
    const { enrollmentAction: action, workshopId } = button.dataset;
    if (action === "full") {
        return;
    }
    if (action === "close-attendees") {
        document.getElementById("attendees-dialog")?.close();
    } else if (action === "attendees") {
        showAttendees(workshopId);
    } else {
        changeEnrollment(workshopId, action, button);
    }
});

// El catálogo se vuelve a dibujar al filtrar o recargar: se colocan de nuevo los botones.
if (workshopsContent) {
    let decorating = false;
    new MutationObserver(() => {
        if (decorating) {
            return;
        }
        decorating = true;
        decorateCards();
        queueMicrotask(() => { decorating = false; });
    }).observe(workshopsContent, { childList: true, subtree: true });
}

window.addEventListener("hashchange", () => {
    if (window.location.hash === "#enrollments") {
        loadMyEnrollments();
    }
});

// Al iniciar, restaurar o cerrar sesión (también al cambiar de cuenta en la misma pestaña) se cargan de nuevo los datos.
window.addEventListener(SESSION_CHANGED_EVENT, loadMyEnrollments);
// app.js ya restauró la sesión antes de que este módulo escuchara el evento.
loadMyEnrollments();
