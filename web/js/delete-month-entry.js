const DELETE_ENTRY_URL = "http://localhost/month-entry/delete";
const monthLabelEl = document.getElementById("monthLabel");
const monthInputEl = document.getElementById("month");
const submitButton = document.querySelector('#delete-form button[type="submit"]');

function showError(message) {
    const errorDiv = document.getElementById("error");

    if (!message) {
        errorDiv.style.display = "none";
        errorDiv.textContent = "";
        return;
    }

    errorDiv.style.display = "block";
    errorDiv.textContent = message;
}

function showSuccess(message) {
    const successDiv = document.getElementById("success");

    if (!message) {
        successDiv.style.display = "none";
        successDiv.textContent = "";
        return;
    }

    successDiv.style.display = "block";
    successDiv.textContent = message;
}

function formatMonthLabel(monthStr) {
    if (!monthStr) return "—";
    const [year, month] = monthStr.split("-");
    const date = new Date(Number(year), Number(month) - 1, 1);
    return date.toLocaleString("ru-RU", { month: "long", year: "numeric" });
}

function initSelectedMonth() {
    const params = new URLSearchParams(window.location.search);
    const selectedMonth = (params.get("month") || "").trim();

    showError("");
    showSuccess("");

    if (!selectedMonth) {
        if (monthLabelEl) {
            monthLabelEl.textContent = "Месяц не выбран";
        }
        if (submitButton) {
            submitButton.disabled = true;
        }
        showError("Сначала выбери месяц в меню удаления.");
        return;
    }

    monthInputEl.value = selectedMonth;
    if (monthLabelEl) {
        const humanMonth = formatMonthLabel(selectedMonth);
        monthLabelEl.textContent = humanMonth.charAt(0).toUpperCase() + humanMonth.slice(1);
    }
}

async function deleteMonthEntry(event) {
    event.preventDefault();

    const month = monthInputEl.value;

    showError("");
    showSuccess("");

    if (!month) {
        showError("Выберите месяц");
        return;
    }

    try {
        const response = await authFetch(
            `${DELETE_ENTRY_URL}?month=` + month,
            {
                method: "DELETE"
            }
        );

        if (!response.ok) {
            const errorText = await response.text();

            showError("Ошибка удаления: " + errorText);
            return;
        }

        showSuccess("Запись успешно удалена");
        setTimeout(() => {
            window.location.href = "delete-month-picker.html";
        }, 500);

    } catch (err) {
        showError("Ошибка сети: " + err.message);
    }
}

// 🔹 обработчик формы
document
    .getElementById("delete-form")
    .addEventListener("submit", deleteMonthEntry);

initSelectedMonth();
