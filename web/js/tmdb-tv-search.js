const TMDB_SERIES_API_URL = "http://localhost/tmdb/searchTV";

const form = document.getElementById("searchForm");
const resultsContainer = document.getElementById("results");

form.addEventListener("submit", async (e) => {
    e.preventDefault();
    const query = document.getElementById("query").value.trim();
    if (!query) return;

    resultsContainer.innerHTML = "Загрузка...";
    console.log(`${TMDB_SERIES_API_URL}?query=` + encodeURIComponent(query));
    try {
        const response = await authFetch(`${TMDB_SERIES_API_URL}?query=` + encodeURIComponent(query));
        if (!response.ok) {
            resultsContainer.innerHTML = "Ошибка при загрузке сериалов";
            return;
        }

        const series = await response.json();
        resultsContainer.innerHTML = "";

        if (series.length === 0) {
            resultsContainer.innerHTML = "Сериалы не найдены";
            return;
        }

        series.forEach(show => {
            const card = document.createElement("div");
            card.className = "show-card";

            const img = document.createElement("img");
            img.src = show.posterUrl;
            img.alt = show.title;

            const title = document.createElement("div");
            title.className = "show-title";
            title.textContent = show.title;

            const creator = document.createElement("div");
            creator.className = "show-creator";
            creator.textContent = show.creator;

            card.appendChild(img);
            card.appendChild(title);
            resultsContainer.appendChild(card);
        });

    } catch (error) {
        resultsContainer.innerHTML = "Ошибка сети";
        console.error(error);
    }
});