const RAWG_API_URL = "http://localhost/rawg/search";

const form = document.getElementById("searchForm");
const resultsContainer = document.getElementById("results");

form.addEventListener("submit", async (e) => {
    e.preventDefault();
    const query = document.getElementById("query").value.trim();
    if (!query) return;

    resultsContainer.innerHTML = "Загрузка...";
    console.log(`${RAWG_API_URL}?query=` + encodeURIComponent(query));
    try {
        const response = await authFetch(`${RAWG_API_URL}?query=` + encodeURIComponent(query));
        if (!response.ok) {
            resultsContainer.innerHTML = "Ошибка при загрузке игр";
            return;
        }

        const games = await response.json();
        resultsContainer.innerHTML = "";

        if (games.length === 0) {
            resultsContainer.innerHTML = "Игры не найдены";
            return;
        }

        games.forEach(game => {
            const card = document.createElement("div");
            card.className = "game-card";

            const img = document.createElement("img");
            img.src = game.coverUrl;
            img.alt = game.title;

            const title = document.createElement("div");
            title.className = "game-title";
            title.textContent = game.title;

            const release_year = document.createElement("div");
            release_year.className = "game-release";
            release_year.textContent = game.releaseYear;

            const rating = document.createElement("div");
            rating.className = "game-rating";
            rating.textContent = game.rating;

            card.appendChild(img);
            card.appendChild(title);
            card.appendChild(release_year);
            card.appendChild(rating);
            resultsContainer.appendChild(card);
        });

    } catch (error) {
        resultsContainer.innerHTML = "Ошибка сети";
        console.error(error);
    }
});