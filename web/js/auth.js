const API_URL = "http://localhost/auth";
// CHANGED: endpoint для проверки, что пользователь реально авторизован по cookie
const USER_INFO_URL = "http://localhost/users/getUserInfo";
// CHANGED: shared-promise для защиты от параллельных refresh-запросов
let refreshInFlight = null;

// ---------------- LOGIN ----------------
async function login(event) {
    event.preventDefault();

    const error = document.getElementById("error");
    error.style.display = "none";
    error.textContent = "";

    const login = document.getElementById("login").value;
    const password = document.getElementById("password").value;

    const response = await fetch(`${API_URL}/login`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        // CHANGED: cookie автоматически включаются браузером
        credentials: "include",
        body: JSON.stringify({ login, password })
    });

    if (!response.ok) {

        error.textContent = "Неверный логин или пароль";

        error.style.display = "block";

        error.style.animation = "none";

        error.offsetHeight;

        error.style.animation = "errorPop 0.35s ease";

        return;

    }

    // CHANGED: токены больше не храним в JS (HttpOnly cookie)
    window.location.href = "../auth_html/main-page.html";
}

// ---------------- CHECK AUTH ----------------
async function checkAuth() {
    // CHANGED: валидируем сессию запросом на защищенный endpoint
    try {
        const response = await authFetch(USER_INFO_URL, { method: "GET" });
        if (!response.ok) {
            window.location.href = "../public_html/login.html";
        }
    } catch (error) {
        window.location.href = "../public_html/login.html";
    }
}

// ---------------- REFRESH ----------------
async function refreshToken() {
    // CHANGED: refresh token берется из HttpOnly cookie, body не нужен
    const response = await fetch(`${API_URL}/refresh`, {
        method: "POST",
        credentials: "include"
    });

    if (!response.ok) {
        return false;
    }

    // CHANGED: сервер сам обновляет cookie, клиенту ничего сохранять не нужно
    return true;
}

// CHANGED: если refresh уже идет, остальные запросы ждут его (без гонки токен-rotation)
async function ensureFreshSession() {
    if (!refreshInFlight) {
        refreshInFlight = refreshToken().finally(() => {
            refreshInFlight = null;
        });
    }
    return refreshInFlight;
}

// ---------------- AUTH REQUEST ----------------
async function authFetch(url, options = {}) {
    // CHANGED: Authorization header больше не ставим вручную
    options.credentials = "include";

    let response = await fetch(url, options);

    if (response.status === 401) {
        const refreshed = await ensureFreshSession();
        if (!refreshed) {
            window.location.href = "../public_html/login.html";
            return response;
        }

        // CHANGED: retry уже с обновленными cookie
        response = await fetch(url, options);
    }

    return response;
}

// ---------------- LOGOUT ----------------
async function logout() {
    await fetch(`${API_URL}/logout`, {
        method: "POST",
        // CHANGED: сервер удаляет auth-cookie
        credentials: "include"
    });

    window.location.href = "../public_html/login.html";
}

function toMainPage() {
    window.location.href='../auth_html/main-page.html';
}
