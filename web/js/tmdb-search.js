const TMDB_API_URL = "http://localhost/tmdb/search";

const form = document.getElementById("searchForm");
const resultsContainer = document.getElementById("results");

form.addEventListener("submit", async (e) => {
    e.preventDefault();
    const query = document.getElementById("query").value.trim();
    if (!query) return;

    resultsContainer.innerHTML = "Загрузка...";
    console.log(`${TMDB_API_URL}?query=` + encodeURIComponent(query));
    try {
        const response = await authFetch(`${TMDB_API_URL}?query=` + encodeURIComponent(query));
        if (!response.ok) {
            resultsContainer.innerHTML = "Ошибка при загрузке фильмов";
            return;
        }

        const movies = await response.json();
        resultsContainer.innerHTML = "";

        if (movies.length === 0) {
            resultsContainer.innerHTML = "Фильмы не найдены";
            return;
        }

        movies.forEach(movie => {
            const card = document.createElement("div");
            card.className = "movie-card";

            const img = document.createElement("img");
            img.src = movie.posterUrl;
            img.alt = movie.title;

            const title = document.createElement("div");
            title.className = "movie-title";
            title.textContent = movie.title;

            card.appendChild(img);
            card.appendChild(title);
            resultsContainer.appendChild(card);
        });

    } catch (error) {
        resultsContainer.innerHTML = "Ошибка сети";
        console.error(error);
    }
});