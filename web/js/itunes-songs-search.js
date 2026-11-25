const ITUNES_API_URL = "http://localhost/itunes/search";

const form = document.getElementById("searchForm");
const resultsContainer = document.getElementById("results");

form.addEventListener("submit", async (e) => {
    e.preventDefault();
    const query = document.getElementById("query").value.trim();
    if (!query) return;

    resultsContainer.innerHTML = "Загрузка...";

    try {
        const response = await authFetch(`${ITUNES_API_URL}?query=` + encodeURIComponent(query));

        if (!response.ok) {
            resultsContainer.innerHTML = "Ошибка при загрузке песен";
            return;
        }

        const tracks = await response.json();
        resultsContainer.innerHTML = "";

        if (tracks.length === 0) {
            resultsContainer.innerHTML = "Песни не найдены";
            return;
        }

        tracks.forEach(track => {
            const card = document.createElement("div");
            card.className = "song-card";

            const img = document.createElement("img");
            img.src = track.coverUrl;
            img.alt = track.title;

            const title = document.createElement("div");
            title.className = "song-title";
            title.textContent = track.title;

            const artist = document.createElement("div");
            artist.className = "song-artist";
            artist.textContent = track.artist;

            const album = document.createElement("div");
            album.className = "song-album";
            album.textContent = track.album;

            // если есть preview
            const audio = document.createElement("audio");
            if (track.previewUrl) {
                audio.src = track.previewUrl;
                audio.controls = true;
            }

            card.appendChild(img);
            card.appendChild(title);
            card.appendChild(artist);
            card.appendChild(album);
            card.appendChild(audio);

            resultsContainer.appendChild(card);
        });

    } catch (error) {
        resultsContainer.innerHTML = "Ошибка сети";
        console.error(error);
    }
});