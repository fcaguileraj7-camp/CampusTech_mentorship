const API_BASE_URL = "http://localhost:8080";

export class ApiError extends Error {
    constructor(status, message) {
        super(message);
        this.name = "ApiError";
        this.status = status;
    }
}

export async function apiRequest(path, { method = "GET", body, token } = {}) {
    const headers = { "Content-Type": "application/json" };

    if (token) {
        headers.Authorization = `Bearer ${token}`;
    }

    const response = await fetch(`${API_BASE_URL}${path}`, {
        method,
        headers,
        body: body === undefined ? undefined : JSON.stringify(body),
    });

    if (!response.ok) {
        const error = await response.json().catch(() => null);
        const message = error?.message ?? `La solicitud falló (HTTP ${response.status}).`;
        throw new ApiError(response.status, message);
    }

    if (response.status === 204) {
        return null;
    }

    return response.json();
}
