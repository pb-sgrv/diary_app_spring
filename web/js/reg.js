const API_URL = "http://localhost/users";

// ---------------- REGISTRATION ----------------
async function registration(event) {
    event.preventDefault();

    const firstName = document.getElementById('firstname').value;
    const lastName = document.getElementById('lastname').value;
    const patronymic = document.getElementById('patronymic').value;
    const login = document.getElementById('login').value;
    const password = document.getElementById('password').value;
    const dateOfBirth = document.getElementById("dob").value;

    const newUser = { firstName, lastName, patronymic, login, password, dateOfBirth };

    try {
        const response = await fetch(`${API_URL}/regUser`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(newUser)
        });

        if (!response.ok) {
            const errorText = await response.text();
            document.getElementById("error").textContent = "Ошибка регистрации: " + errorText;
            return;
        }

        window.location.href = "../public_html/reg-success.html";
    } catch (err) {
        document.getElementById("error").textContent = "Ошибка сети: " + err.message;
    }
}

// подключаем обработчик события после загрузки документа
document.getElementById("regForm").addEventListener("submit", registration);