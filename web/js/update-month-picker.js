const GET_ALL_ENTRIES_URL = "http://localhost/month-entry/get-all";
const FALLBACK_COVER_URL = "../images/8102861711578630445-128.png";

const monthPickerGrid = document.getElementById("monthPickerGrid");
const errorEl = document.getElementById("error");

function setError(message) {
    if (errorEl) {
        errorEl.textContent = message || "";
    }
}

function formatMonthLabel(monthStr) {
    const [year, month] = monthStr.split("-");
    const date = new Date(Number(year), Number(month) - 1, 1);
    return date.toLocaleString("ru-RU", { month: "long", year: "numeric" });
}

function getMoodEmoji(rating) {
    if (rating == null) return "❓";
    switch (rating) {
        case 10: return "🤩";
        case 9:  return "😍";
        case 8:  return "😊";
        case 7:  return "🙂";
        case 6:  return "😌";
        case 5:  return "😐";
        case 4:  return "😕";
        case 3:  return "😟";
        case 2:  return "😢";
        case 1:  return "😭";
        case 0:  return "💀";
        default:
            if (rating >= 9.5) return "🤩";
            if (rating >= 8.5) return "😍";
            if (rating >= 7.5) return "😊";
            if (rating >= 6.5) return "🙂";
            if (rating >= 5.5) return "😌";
            if (rating >= 4.5) return "😐";
            if (rating >= 3.5) return "😕";
            if (rating >= 2.5) return "😟";
            if (rating >= 1.5) return "😢";
            if (rating >= 0.5) return "😭";
            return "💀";
    }
}


function renderMonthCard(entry) {
    const card = document.createElement("button");
    card.type = "button";
    card.className = "month-picker-card";

    card.innerHTML = `
        <span class="month-picker-title">${formatMonthLabel(entry.month)}</span>
        <span class="month-picker-mood">
            <b>${getMoodEmoji(entry.moodRating)}</b>
            <span>${entry.moodRating ?? "?"}/10</span>
        </span>
        <span class="month-picker-thoughts">${entry.thoughts || "Нет заметок"}</span>

    `;

    card.addEventListener("click", () => {
        window.location.href = `update-month-entry.html?month=${encodeURIComponent(entry.month)}`;
    });

    return card;
}

async function loadMonthsForUpdate() {
    setError("");
    monthPickerGrid.innerHTML = `<div class="empty-media-hint">Загрузка месяцев...</div>`;

    try {
        const response = await authFetch(GET_ALL_ENTRIES_URL, { method: "GET" });
        if (!response.ok) {
            setError("Не удалось загрузить месяцы.");
            monthPickerGrid.innerHTML = "";
            return;
        }

        const entries = await response.json();
        const orderedEntries = (entries || [])
            .filter(entry => entry.month)
            .sort((a, b) => b.month.localeCompare(a.month));

        monthPickerGrid.innerHTML = "";

        if (!orderedEntries.length) {
            monthPickerGrid.innerHTML = `<div class="empty-media-hint">Сначала создайте хотя бы одну запись.</div>`;
            return;
        }

        orderedEntries.forEach(entry => {
            monthPickerGrid.appendChild(renderMonthCard(entry));
        });
    } catch (error) {
        setError("Ошибка сети: " + error.message);
        monthPickerGrid.innerHTML = "";
    }
}

loadMonthsForUpdate();
