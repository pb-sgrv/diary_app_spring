async function diaryFetch(url, options = {}) {
    if (new URL(url, location.href).origin !== location.origin) {
        throw new Error("Expected a local diary URL");
    }
    const headers = new Headers(options.headers);
    if (!/^(GET|HEAD|OPTIONS)$/i.test(options.method || "GET")) {
        const response = await fetch("/csrf", { cache: "no-store" });
        if (!response.ok) throw new Error("Не удалось получить токен защиты");
        const { headerName, token } = await response.json();
        headers.set(headerName, token);
    }
    return fetch(url, { ...options, headers, mode: "same-origin" });
}
