// 🔹 URLs
const CREATE_ENTRY_URL = "http://localhost/month-entry/create-update";
const GET_ENTRY_URL = "http://localhost/month-entry/get";
const ITUNES_API_URL = "http://localhost/itunes/search";
const TMDB_API_URL = "http://localhost/tmdb/search";
const TMDB_SERIES_API_URL = "http://localhost/tmdb/searchTV";
const RAWG_API_URL = "http://localhost/rawg/search";
const GBOOKS_API_URL = "http://localhost/gbooks/search";
const NOMINATIM_SEARCH_URL = "https://nominatim.openstreetmap.org/search";
const FALLBACK_COVER_URL = "../public_html/8102861711578630445-128.png";
const pageMode = document.body.dataset.pageMode || "create";
let lastPlaceSearchAt = 0;


// 🔹 Универсальное состояние медиа
const mediaState = {
    songs: [],
    movies: [],
    series: [],
    books: [],
    games: [],
    places: [],
    photos: []
};

function setFormError(message) {
    const error = document.getElementById("error");

    if (!error) return;

    if (message && message.trim() !== "") {
        error.textContent = message;
        error.style.display = "block";
    } else {
        error.textContent = "";
        error.style.display = "none";
    }
}

function escapeHtml(value) {
    return String(value ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll("\"", "&quot;");
}

// FIX: для кнопки "Добавить" нельзя сравнивать медиа только по названию,
// иначе разные песни/фильмы/книги с одинаковым title блокируют друг друга.
function getMediaKey(item) {
    if (item.externalId) {
        return `external:${item.externalId}`;
    }

    const fallbackParts = [
        item.title,
        item.artist,
        item.album,
        item.releaseYear,
        item.director,
        item.creator,
        item.author,
        item.pages,
        item.publisher,
        item.platform,
        item.genre,
        item.coverUrl,
        item.posterUrl,
        item.previewUrl
    ].filter(value => value !== undefined && value !== null && value !== "");

    return `fallback:${fallbackParts.join("|")}`;
}

// 🔹 Универсальная функция toggle поиска
function toggleSearch(type) {
    const block = document.getElementById(`search-${type}`);
    if (block.style.display === "none") {
        block.style.display = "block";
    } else {
        block.style.display = "none";
        // очистка поля поиска и результатов
        const input = block.querySelector("input");
        const results = block.querySelector("div");
        if (input) input.value = "";
        if (results) results.innerHTML = "";
    }
}

// 🔹 Универсальное добавление медиа
function addMedia(type, item, mapFn) {
    const mapped = mapFn(item);
    const mediaKey = getMediaKey(mapped);

    if (!mediaState[type].some(i => getMediaKey(i) === mediaKey)) {
        mediaState[type].push(mapped);
        renderMedia(type);
        return true;
    }

    return false;
}

// 🔹 Универсальный рендер
function renderMedia(type) {
    const container = document.getElementById(`${type}-list`);
    if (!container) return;

    container.innerHTML = "";

    if (mediaState[type].length === 0) {
        container.innerHTML = `<div class="empty-media-hint">Пока ничего не добавлено</div>`;
        return;
    }

    mediaState[type].forEach((item, index) => {
        const div = document.createElement("div");
        div.className = "media-card";
        const subtitle = item.subtitle ? item.subtitle : "";
        const coverUrl = item.coverUrl || item.posterUrl || FALLBACK_COVER_URL;

        div.innerHTML = `
            <img src="${coverUrl}" width="60" alt="${item.title}">
            <div class="media-info">
                <b>${item.title}</b><br>
                ${subtitle}
            </div>
            <button onclick="removeMedia('${type}', ${index})">Удалить</button>
        `;

        container.appendChild(div);
    });

    updateAddButtonsState(type);
}

// 🔹 Удаление медиа
function removeMedia(type, index) {
    mediaState[type].splice(index, 1);
    renderMedia(type);
}

function isMediaAdded(type, mediaKey) {
    return mediaState[type].some(item => getMediaKey(item) === mediaKey);
}

function setAddButtonState(button, isAdded) {
    button.textContent = isAdded ? "Добавлено" : "Добавить";
    button.disabled = isAdded;
    button.classList.toggle("is-added", isAdded);
}

function updateAddButtonsState(type) {
    const buttons = document.querySelectorAll(`.media-add-btn[data-media-type="${type}"]`);
    buttons.forEach(button => {
        const mediaKey = button.dataset.mediaKey || "";
        setAddButtonState(button, isMediaAdded(type, mediaKey));
    });
}

// 🔹 Мапперы
function mapSong(track) {
    const details = [track.artist, track.album].filter(Boolean).join(" • ");
    return {
        title: track.title,
        externalId: track.externalId,
        coverUrl: track.coverUrl,
        artist: track.artist,
        album: track.album,
        previewUrl: track.previewUrl,
        subtitle: details
    };
}

function mapMovie(movie) {
    return {
        externalId: movie.externalId,
        title: movie.title,
        releaseYear: movie.releaseYear,
        director: movie.director,
        posterUrl: movie.posterUrl,
        subtitle: [
            movie.releaseYear,
            movie.director ? `Режиссер: ${movie.director}` : null
        ].filter(Boolean).join(" • ")
    };
}
function mapTV(show) {
    return {
        externalId: show.externalId,
        title: show.title,
        posterUrl: show.posterUrl,
        creator: show.creator,
        subtitle: show.creator ? `Создатель: ${show.creator}` : ""
    };
}
function mapGames(game) {
    const details = [
        game.releaseYear,
        game.platform,
        game.genre,
        game.rating ? `Рейтинг: ${game.rating}` : null
    ].filter(Boolean).join(" • ");

    return {
        externalId: game.externalId,
        title: game.title,
        coverUrl: game.coverUrl,
        platform: game.platform,
        genre: game.genre,
        releaseYear: game.releaseYear,
        rating: game.rating,
        subtitle: details,
    };
}

function mapBooks(book) {
    const details = [book.author, book.publisher].filter(Boolean).join(" • ");
    return {
        externalId: book.externalId,
        title: book.title,
        coverUrl: book.coverUrl,
        author: book.author,
        pages: book.pages,
        publisher: book.publisher,
        subtitle: details,
    }
}

function mapExistingSong(song) {
    const details = [song.artist, song.album].filter(Boolean).join(" • ");
    return {
        title: song.title,
        externalId: song.externalId,
        coverUrl: song.coverUrl,
        artist: song.artist,
        album: song.album,
        previewUrl: song.previewUrl,
        subtitle: details
    };
}

function mapExistingMovie(movie) {
    return {
        externalId: movie.externalId,
        title: movie.title,
        releaseYear: movie.releaseYear,
        director: movie.director,
        posterUrl: movie.posterUrl,
        subtitle: [
            movie.releaseYear,
            movie.director ? `Режиссер: ${movie.director}` : null
        ].filter(Boolean).join(" • ")
    };
}

function mapExistingSeries(show) {
    return {
        externalId: show.externalId,
        title: show.title,
        posterUrl: show.posterUrl,
        creator: show.creator,
        subtitle: show.creator ? `Создатель: ${show.creator}` : ""
    };
}

function mapExistingBook(book) {
    const details = [book.author, book.publisher].filter(Boolean).join(" • ");
    return {
        externalId: book.externalId,
        title: book.title,
        coverUrl: book.coverUrl,
        subtitle: details
    };
}

function mapExistingGame(game) {
    const details = [
        game.releaseYear,
        game.platform,
        game.genre,
        game.rating ? `Рейтинг: ${game.rating}` : null
    ].filter(Boolean).join(" • ");

    return {
        externalId: game.externalId,
        title: game.title,
        coverUrl: game.coverUrl,
        platform: game.platform,
        genre: game.genre,
        releaseYear: game.releaseYear,
        rating: game.rating,
        subtitle: details
    };
}

function mapExistingPhoto(photo) {
    return {
        id: photo.id,
        filePath: photo.filePath,
        description: photo.description || "",
        subtitle: photo.description || ""
    };
}

function mapExistingPlace(place) {
    return {
        name: place.name || "",
        locationText: place.locationText || "",
        visitDate: place.visitDate || "",
        category: place.category || "other",
        mapUrl: place.mapUrl || "",
        latitude: place.latitude ?? null,
        longitude: place.longitude ?? null,
        notes: place.notes || ""
    };
}

function resetMediaState() {
    mediaState.songs = [];
    mediaState.movies = [];
    mediaState.series = [];
    mediaState.books = [];
    mediaState.games = [];
    mediaState.places = [];
    mediaState.photos = [];
}

function renderAllMedia() {
    renderMedia("songs");
    renderMedia("movies");
    renderMedia("series");
    renderMedia("games");
    renderMedia("books");
    renderPlaces();
    renderPhotos();
}

function applyEntryToForm(entry) {
    document.getElementById("month").value = entry.month || "";
    document.getElementById("mood").value = entry.moodRating ?? "";
    document.getElementById("thoughts").value = entry.thoughts || "";

    resetMediaState();
    mediaState.songs = (entry.songs || []).map(mapExistingSong);
    mediaState.movies = (entry.movies || []).map(mapExistingMovie);
    mediaState.series = (entry.series || []).map(mapExistingSeries);
    mediaState.books = (entry.books || []).map(mapExistingBook);
    mediaState.games = (entry.games || []).map(mapExistingGame);
    mediaState.places = (entry.places || []).map(mapExistingPlace);
    // CHANGED: при обновлении подгружаем уже сохраненные фото, чтобы они жили как часть общей записи месяца.
    mediaState.photos = (entry.photos || []).map(mapExistingPhoto);
    renderAllMedia();
}

async function loadExistingEntry(month) {
    if (!month) return;
    setFormError("");
    try {
        const response = await authFetch(`${GET_ENTRY_URL}?month=${encodeURIComponent(month)}`);
        if (!response.ok) {
            setFormError("Запись за этот месяц не найдена.");
            return;
        }
        const entry = await response.json();
        applyEntryToForm(entry);
    } catch (error) {
        setFormError("Ошибка загрузки записи: " + error.message);
    }
}

function formatMonthLabel(monthStr) {
    if (!monthStr) return "";
    const [year, month] = monthStr.split("-");
    const date = new Date(Number(year), Number(month) - 1, 1);
    return date.toLocaleString("ru-RU", { month: "long", year: "numeric" });
}

function getPlaceCategoryLabel(category) {
    const labels = {
        city: "Город",
        cafe: "Кафе",
        museum: "Музей",
        park: "Парк",
        trip: "Поездка",
        other: "Другое"
    };

    return labels[category] || labels.other;
}

function inferPlaceCategory(result) {
    const type = `${result.class || ""}:${result.type || ""}`.toLowerCase();

    if (type.includes("amenity:cafe") || type.includes("amenity:restaurant") || type.includes("amenity:bar")) {
        return "cafe";
    }

    if (type.includes("tourism:museum")) {
        return "museum";
    }

    if (type.includes("leisure:park") || type.includes("boundary:national_park")) {
        return "park";
    }

    if (type.includes("place:city") || type.includes("place:town") || type.includes("place:village")) {
        return "city";
    }

    if (type.includes("tourism:") || type.includes("historic:")) {
        return "trip";
    }

    return "other";
}

function getPlaceDisplayName(result) {
    if (result.name) return result.name;
    return (result.display_name || "").split(",")[0] || "Место";
}

function buildOpenStreetMapUrl(latitude, longitude) {
    if (!latitude || !longitude) return "";
    return `https://www.openstreetmap.org/?mlat=${encodeURIComponent(latitude)}&mlon=${encodeURIComponent(longitude)}#map=16/${encodeURIComponent(latitude)}/${encodeURIComponent(longitude)}`;
}

function clearPlaceSearchResults() {
    const results = document.getElementById("placeSearchResults");
    if (results) results.innerHTML = "";
}

function fillPlaceFormFromSearchResult(result) {
    const latitude = result.lat || "";
    const longitude = result.lon || "";
    const name = getPlaceDisplayName(result);

    document.getElementById("placeName").value = name;
    document.getElementById("placeLocation").value = result.display_name || name;
    document.getElementById("placeCategory").value = inferPlaceCategory(result);
    document.getElementById("placeMapUrl").value = buildOpenStreetMapUrl(latitude, longitude);
    document.getElementById("placeLatitude").value = latitude;
    document.getElementById("placeLongitude").value = longitude;
    clearPlaceSearchResults();
}

function renderPlaceSearchResults(results) {
    const container = document.getElementById("placeSearchResults");
    if (!container) return;

    if (!results.length) {
        container.innerHTML = `<div class="empty-media-hint">Места не найдены</div>`;
        return;
    }

    container.innerHTML = "";
    results.forEach((result, index) => {
        const button = document.createElement("button");
        button.type = "button";
        button.className = "place-search-result";
        button.onclick = () => fillPlaceFormFromSearchResult(result);
        button.innerHTML = `
            <b>${escapeHtml(getPlaceDisplayName(result))}</b>
            <span>${escapeHtml(result.display_name || "")}</span>
            <small>${escapeHtml(getPlaceCategoryLabel(inferPlaceCategory(result)))}</small>
        `;
        container.appendChild(button);
    });
}

async function searchPlaces() {
    const query = document.getElementById("placeSearchQuery")?.value.trim() || "";
    const resultsContainer = document.getElementById("placeSearchResults");

    if (!query) {
        setFormError("Введите место для поиска.");
        return;
    }

    const now = Date.now();
    if (now - lastPlaceSearchAt < 1000) {
        setFormError("Поиск мест можно запускать не чаще одного раза в секунду.");
        return;
    }
    lastPlaceSearchAt = now;

    if (resultsContainer) {
        resultsContainer.innerHTML = `<div class="empty-media-hint">Ищем место...</div>`;
    }

    setFormError("");

    try {
        const searchParams = new URLSearchParams({
            q: query,
            format: "jsonv2",
            addressdetails: "1",
            limit: "5",
            "accept-language": "ru"
        });
        const response = await fetch(`${NOMINATIM_SEARCH_URL}?${searchParams.toString()}`);

        if (!response.ok) {
            setFormError("Не удалось выполнить поиск места.");
            if (resultsContainer) resultsContainer.innerHTML = "";
            return;
        }

        const results = await response.json();
        renderPlaceSearchResults(results);
    } catch (error) {
        setFormError("Ошибка поиска места: " + error.message);
        if (resultsContainer) resultsContainer.innerHTML = "";
    }
}

function clearPlaceForm() {
    const fields = ["placeName", "placeLocation", "placeVisitDate", "placeMapUrl", "placeLatitude", "placeLongitude", "placeNotes"];
    fields.forEach(id => {
        const field = document.getElementById(id);
        if (field) field.value = "";
    });

    const category = document.getElementById("placeCategory");
    if (category) category.value = "other";
    clearPlaceSearchResults();
}

function addPlaceFromForm() {
    const name = document.getElementById("placeName")?.value.trim() || "";
    const locationText = document.getElementById("placeLocation")?.value.trim() || "";
    const visitDate = document.getElementById("placeVisitDate")?.value || "";
    const category = document.getElementById("placeCategory")?.value || "other";
    const mapUrl = document.getElementById("placeMapUrl")?.value.trim() || "";
    const latitudeValue = document.getElementById("placeLatitude")?.value || "";
    const longitudeValue = document.getElementById("placeLongitude")?.value || "";
    const notes = document.getElementById("placeNotes")?.value.trim() || "";

    if (!name && !locationText && !notes) {
        setFormError("Добавьте хотя бы название, адрес или заметку для места.");
        return;
    }

    mediaState.places.push({
        name,
        locationText,
        visitDate,
        category,
        mapUrl,
        latitude: latitudeValue ? Number(latitudeValue) : null,
        longitude: longitudeValue ? Number(longitudeValue) : null,
        notes
    });

    setFormError("");
    clearPlaceForm();
    renderPlaces();
}

function removePlace(index) {
    mediaState.places.splice(index, 1);
    renderPlaces();
}

function renderPlaces() {
    const container = document.getElementById("places-list");
    if (!container) return;

    container.innerHTML = "";

    if (mediaState.places.length === 0) {
        container.innerHTML = `<div class="empty-media-hint">Пока нет мест</div>`;
        return;
    }

    mediaState.places.forEach((place, index) => {
        const div = document.createElement("div");
        div.className = "place-entry-card";

        const meta = [
            place.visitDate ? escapeHtml(place.visitDate) : null,
            place.locationText ? escapeHtml(place.locationText) : null,
            getPlaceCategoryLabel(place.category)
        ].filter(Boolean).join(" • ");

        div.innerHTML = `
            <div class="place-entry-pin"></div>
            <div class="place-entry-content">
                <b>${escapeHtml(place.name || "Место")}</b>
                <span>${meta}</span>
                ${place.notes ? `<p>${escapeHtml(place.notes)}</p>` : ""}
                ${place.mapUrl ? `<small>${escapeHtml(place.mapUrl)}</small>` : ""}
            </div>
            <button type="button" onclick="removePlace(${index})">Удалить</button>
        `;

        container.appendChild(div);
    });
}

document.addEventListener("play", event => {
    if (event.target.tagName !== "AUDIO") {
        return;
    }

    document.querySelectorAll("audio").forEach(audio => {
        if (audio !== event.target) {
            audio.pause();
            audio.currentTime = 0; // если нужно продолжать с того же места, убери эту строку
        }
    });
}, true);
// 🔹 Поиск песен
async function searchSongs() {
    const query = document.getElementById("songQuery").value.trim();
    if (!query) return;

    const resultsContainer = document.getElementById("songResults");
    resultsContainer.innerHTML = "Загрузка...";

    try {
        const response = await authFetch(`${ITUNES_API_URL}?query=` + encodeURIComponent(query));
        if (!response.ok) {
            resultsContainer.innerHTML = "Ошибка поиска";
            return;
        }

        const tracks = await response.json();
        resultsContainer.innerHTML = "";

        if (tracks.length === 0) {
            resultsContainer.innerHTML = "Песни не найдены";
            return;
        }

        tracks.forEach(track => {
            const mediaKey = getMediaKey(mapSong(track));
            const card = document.createElement("div");
            card.className = "media-card";

            // Обёртка для текста
            const info = document.createElement("div");
            info.className = "media-info";
            info.innerHTML = `<b>${track.title}</b><br>${track.artist}<br>${track.album || ""}`;

            // Audio, если есть
            if (track.previewUrl) {
                const audio = document.createElement("audio");
                audio.src = track.previewUrl;
                audio.controls = true;
                audio.style.display = "block";
                audio.style.marginTop = "5px";
                info.appendChild(audio);
            }

            const img = document.createElement("img");
            img.src = track.coverUrl;
            img.className = "media-img";

            const btn = document.createElement("button");
            btn.type = "button";
            btn.className = "media-add-btn";
            btn.dataset.mediaType = "songs";
            // FIX: кнопка привязана к конкретному треку, а не только к его названию.
            btn.dataset.mediaKey = mediaKey;
            setAddButtonState(btn, isMediaAdded("songs", mediaKey));
            btn.onclick = () => {
                const added = addMedia("songs", track, mapSong);
                if (added) {
                    setAddButtonState(btn, true);
                }
            };

            card.appendChild(img);
            card.appendChild(info);
            card.appendChild(btn);

            resultsContainer.appendChild(card);
        });
    } catch (error) {
        resultsContainer.innerHTML = "Ошибка сети";
        console.error(error);
    }
}

// 🔹 Поиск фильмов
async function searchMovies() {
    const query = document.getElementById("movieQuery").value.trim();
    if (!query) return;

    const resultsContainer = document.getElementById("movieResults");
    resultsContainer.innerHTML = "Загрузка...";

    try {
        const response = await authFetch(`${TMDB_API_URL}?query=` + encodeURIComponent(query));
        if (!response.ok) {
            resultsContainer.innerHTML = "Ошибка поиска";
            return;
        }

        const movies = await response.json();
        resultsContainer.innerHTML = "";

        if (movies.length === 0) {
            resultsContainer.innerHTML = "Фильмы не найдены";
            return;
        }

        movies.forEach(movie => {
            const mediaKey = getMediaKey(mapMovie(movie));
            const card = document.createElement("div");
            card.className = "media-card";

            // Обёртка для текста
            const info = document.createElement("div");
            info.className = "media-info";
            info.innerHTML = `<b>${movie.title}</b><br>${movie.releaseYear}<br>`;

            const img = document.createElement("img");
            img.src = movie.posterUrl;
            img.className = "media-img";

            const btn = document.createElement("button");
            btn.type = "button";
            btn.className = "media-add-btn";
            btn.dataset.mediaType = "movies";
            // FIX: одинаковые названия фильмов больше не блокируют друг друга.
            btn.dataset.mediaKey = mediaKey;
            setAddButtonState(btn, isMediaAdded("movies", mediaKey));
            btn.onclick = () => {
                const added = addMedia("movies", movie, mapMovie);
                if (added) {
                    setAddButtonState(btn, true);
                }
            };

            card.appendChild(img);
            card.appendChild(info);
            card.appendChild(btn);

            resultsContainer.appendChild(card);

        });
    } catch (error) {
        resultsContainer.innerHTML = "Ошибка сети";
        console.error(error);
    }
}

// 🔹 Поиск сериалов
async function searchTV() {
    const query = document.getElementById("tvQuery").value.trim();
    if (!query) return;

    const resultsContainer = document.getElementById("tvResults");
    resultsContainer.innerHTML = "Загрузка...";

    try {
        const response = await authFetch(`${TMDB_SERIES_API_URL}?query=` + encodeURIComponent(query));
        if (!response.ok) {
            resultsContainer.innerHTML = "Ошибка поиска";
            return;
        }

        const series = await response.json();
        resultsContainer.innerHTML = "";

        if (series.length === 0) {
            resultsContainer.innerHTML = "Сериалы не найдены";
            return;
        }

        series.forEach(show => {
            const mediaKey = getMediaKey(mapTV(show));
            const card = document.createElement("div");
            card.className = "media-card";

            // Обёртка для текста
            const info = document.createElement("div");
            info.className = "media-info";
            info.innerHTML = `<b>${show.title}</b>`;

            const img = document.createElement("img");
            img.src = show.posterUrl;
            img.className = "media-img";

            const btn = document.createElement("button");
            btn.type = "button";
            btn.className = "media-add-btn";
            btn.dataset.mediaType = "series";
            // FIX: сериалы сравниваются по ключу результата поиска, не по title.
            btn.dataset.mediaKey = mediaKey;
            setAddButtonState(btn, isMediaAdded("series", mediaKey));
            btn.onclick = () => {
                const added = addMedia("series", show, mapTV);
                if (added) {
                    setAddButtonState(btn, true);
                }
            };

            card.appendChild(img);
            card.appendChild(info);
            card.appendChild(btn);

            resultsContainer.appendChild(card);

        });
    } catch (error) {
        resultsContainer.innerHTML = "Ошибка сети";
        console.error(error);
    }
}

// 🔹 Поиск игр
async function searchGames() {
    const query = document.getElementById("gameQuery").value.trim();
    if (!query) return;

    const resultsContainer = document.getElementById("gameResults");
    resultsContainer.innerHTML = "Загрузка...";

    try {
        const response = await authFetch(`${RAWG_API_URL}?query=` + encodeURIComponent(query));
        if (!response.ok) {
            resultsContainer.innerHTML = "Ошибка поиска";
            return;
        }

        const games = await response.json();
        resultsContainer.innerHTML = "";

        if (games.length === 0) {
            resultsContainer.innerHTML = "Игры не найдены";
            return;
        }

        games.forEach(game => {
            const mediaKey = getMediaKey(mapGames(game));
            const card = document.createElement("div");
            card.className = "media-card";

            // Обёртка для текста
            const info = document.createElement("div");
            info.className = "media-info";
            const gameDetails = [
                game.releaseYear,
                game.platform,
                game.genre,
                game.rating ? `Рейтинг: ${game.rating}` : null
            ].filter(Boolean).join(" • ");
            info.innerHTML = `<b>${game.title}</b><br>${gameDetails}`;

            const img = document.createElement("img");
            img.src = game.coverUrl || FALLBACK_COVER_URL;
            img.className = "media-img";

            const btn = document.createElement("button");
            btn.type = "button";
            btn.className = "media-add-btn";
            btn.dataset.mediaType = "games";
            // FIX: игры с одинаковым названием остаются отдельными вариантами.
            btn.dataset.mediaKey = mediaKey;
            setAddButtonState(btn, isMediaAdded("games", mediaKey));
            btn.onclick = () => {
                const added = addMedia("games", game, mapGames);
                if (added) {
                    setAddButtonState(btn, true);
                }
            };

            card.appendChild(img);
            card.appendChild(info);
            card.appendChild(btn);

            resultsContainer.appendChild(card);

        });
    } catch (error) {
        resultsContainer.innerHTML = "Ошибка сети";
        console.error(error);
    }
}

// 🔹 Поиск книг
async function searchBooks() {
    const query = document.getElementById("bookQuery").value.trim();
    if (!query) return;

    const resultsContainer = document.getElementById("bookResults");
    resultsContainer.innerHTML = "Загрузка...";

    try {
        const response = await authFetch(`${GBOOKS_API_URL}?query=` + encodeURIComponent(query));
        if (!response.ok) {
            resultsContainer.innerHTML = "Ошибка поиска";
            return;
        }

        const books = await response.json();
        resultsContainer.innerHTML = "";

        if (books.length === 0) {
            resultsContainer.innerHTML = "Книги не найдены";
            return;
        }

        books.forEach(book => {
            const mediaKey = getMediaKey(mapBooks(book));
            const card = document.createElement("div");
            card.className = "media-card";

            // Обёртка для текста
            const info = document.createElement("div");
            info.className = "media-info";
            const author = book.author ? book.author : "";
            info.innerHTML = `
                <b>${book.title}</b><br>
                ${author}
            `;

            const img = document.createElement("img");
            img.src = book.coverUrl;
            img.className = "media-img";

            const btn = document.createElement("button");
            btn.type = "button";
            btn.className = "media-add-btn";
            btn.dataset.mediaType = "books";
            // FIX: книги отличаем по внешнему id или набору полей, а не только по названию.
            btn.dataset.mediaKey = mediaKey;
            setAddButtonState(btn, isMediaAdded("books", mediaKey));
            btn.onclick = () => {
                const added = addMedia("books", book, mapBooks);
                if (added) {
                    setAddButtonState(btn, true);
                }
            };

            card.appendChild(img);
            card.appendChild(info);
            card.appendChild(btn);

            resultsContainer.appendChild(card);

        });
    } catch (error) {
        resultsContainer.innerHTML = "Ошибка сети";
        console.error(error);
    }
}

// 🔹 Submit формы
async function createUpdateEntry(event) {
    event.preventDefault();

    const formData = new FormData();

    const month = document.getElementById('month').value;
    const mood = document.getElementById('mood').value;
    const thoughts = document.getElementById('thoughts').value;

    const entryDto = {
        month: month,
        thoughts: thoughts,
        moodRating: Number(mood),
        songs: mediaState.songs,
        movies: mediaState.movies,
        series: mediaState.series,
        books: mediaState.books,
        games: mediaState.games,
        // CHANGED: отправляем все фото: сохраненные по id, новые по порядку файлов, вместе с описаниями.
        photos: mediaState.photos
            .map(photo => ({
                id: photo.id ?? null,
                filePath: photo.filePath || null,
                description: photo.description || ""
            })),
        places: mediaState.places
    };

    formData.append(
        "entry",
        new Blob(
            [JSON.stringify(entryDto)],
            {type: "application/json"}
        )
    );

    mediaState.photos.forEach(photo => {
        if (photo.file) {
            formData.append("photos", photo.file);
        }
    });

    setFormError("");

    try {
        const response = await authFetch(CREATE_ENTRY_URL, {
            method: "POST",
            body: formData
        });

        if (!response.ok) {
            const errorText = await response.text();
            setFormError("Ошибка сохранения: " + errorText);
            return;
        }
        setFormError("");
        if (pageMode === "create") {
            // CHANGED: после успешного создания обновляем страницу формы
            window.location.reload();
            return;
        }
        // CHANGED: после успешного обновления возвращаем в меню выбора месяца
        window.location.href = "update-month-picker.html";
    } catch (err) {
        setFormError("Ошибка сети: " + err.message);
    }
}

function initPageByMode() {
    const formTitle = document.getElementById("formTitle");
    const formSubtitle = document.getElementById("formSubtitle");
    const submitBtn = document.getElementById("submitBtn");
    const monthInput = document.getElementById("month");

    if (pageMode === "update") {
        // CHANGED: отдельный режим обновления с автозаполнением существующей записи
        if (formTitle) formTitle.textContent = "Обновить запись";
        if (formSubtitle) formSubtitle.textContent = "Выберите месяц, запись подгрузится автоматически, после этого отредактируйте поля.";
        if (submitBtn) submitBtn.textContent = "Сохранить изменения";

        const monthDisplay = document.getElementById("monthDisplay");
        const params = new URLSearchParams(window.location.search);
        const monthFromQuery = params.get("month");
        if (!monthFromQuery) {
            window.location.href = "update-month-picker.html";
            return;
        }
        monthInput.value = monthFromQuery;
        if (monthDisplay) {
            monthDisplay.value = formatMonthLabel(monthFromQuery);
        }
        loadExistingEntry(monthFromQuery);
    } else {
        if (formTitle) formTitle.textContent = "Создать запись";
        if (formSubtitle) formSubtitle.textContent = "Заполни основные поля и добавь медиа, которое запомнилось за месяц.";
        if (submitBtn) submitBtn.textContent = "Сохранить запись";
    }
}

function handlePhotoSelect(event) {
    const files = Array.from(event.target.files);
    files.forEach(file => {
        mediaState.photos.push({
            file: file,
            previewUrl: URL.createObjectURL(file),
            description: ""
        });
    });
    renderPhotos();
}

function renderPhotos() {
    const container = document.getElementById("photos-list");
    if (!container) return;

    container.innerHTML = "";

    if (mediaState.photos.length === 0) {
        container.innerHTML =
            `<div class="empty-media-hint">
                Пока нет фотографий
            </div>`;
        return;
    }

    mediaState.photos.forEach((photo, index) => {
        const div = document.createElement("div");
        div.className = "photo-card";
        const photoSrc = photo.previewUrl || photo.filePath || FALLBACK_COVER_URL;
        div.innerHTML = `
            <img
                src="${photoSrc}"
                class="photo-preview"
                alt="photo"
            >
            <div class="photo-card-body">
                <label class="photo-description-label" for="photo-description-${index}">
                    Описание
                </label>
                <textarea
                    id="photo-description-${index}"
                    class="photo-description-input"
                    placeholder="Мысли и воспоминания связанные с фото"
                    rows="3"
                    oninput="updatePhotoDescription(${index}, this.value)"
                >${escapeHtml(photo.description || "")}</textarea>
            </div>
            <button
                type="button"
                onclick="removePhoto(${index})"
            >
                Удалить
            </button>
        `;
        container.appendChild(div);
    });
}

function updatePhotoDescription(index, description) {
    if (!mediaState.photos[index]) return;
    mediaState.photos[index].description = description;
}

function removePhoto(index) {
    mediaState.photos.splice(index, 1);
    renderPhotos();
}

const photoUploadArea = document.getElementById("photoUploadArea");

// Глобально запрещаем браузеру открывать файл
document.addEventListener("dragover", event => {
    event.preventDefault();
});

document.addEventListener("drop", event => {
    event.preventDefault();
});

// Для upload area
["dragenter", "dragover", "dragleave", "drop"].forEach(eventName => {
    photoUploadArea.addEventListener(eventName, event => {
        event.preventDefault();
        event.stopPropagation();
    });
});

// Подсветка зоны
photoUploadArea.addEventListener("dragover", () => {
    photoUploadArea.classList.add("dragover");
});

// Убираем подсветку
photoUploadArea.addEventListener("dragleave", () => {
    photoUploadArea.classList.remove("dragover");
});

// Drop файлов
photoUploadArea.addEventListener("drop", event => {
    photoUploadArea.classList.remove("dragover");

    const files = Array.from(event.dataTransfer.files);

    files.forEach(file => {
        if (!file.type.startsWith("image/")) {
            return;
        }

        mediaState.photos.push({
            file: file,
            previewUrl: URL.createObjectURL(file),
            description: ""
        });
    });

    renderPhotos();
});

// 🔹 Event listeners
document.getElementById("entry-form").addEventListener("submit", createUpdateEntry);
initPageByMode();
renderAllMedia();
document.getElementById("photoInput").addEventListener("change", handlePhotoSelect);
