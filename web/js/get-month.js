const GET_ENTRY_URL = "http://localhost/month-entry/get";
const FALLBACK_COVER_URL = "../public_html/8102861711578630445-128.png";

const params = new URLSearchParams(window.location.search);
const monthParam = params.get("month");

const monthTitle = document.getElementById("monthTitle");
const monthContent = document.getElementById("monthContent");

let currentPreviewAudio = null;

const photoCarouselState = {
    photos: [],
    activeIndex: 0
};

function escapeHtml(value) {
    return String(value ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll("\"", "&quot;");
}

function formatMonthLabel(monthStr) {
    if (!monthStr) return "Неизвестный месяц";
    const [year, month] = monthStr.split("-");
    const date = new Date(Number(year), Number(month) - 1, 1);
    const result = date.toLocaleString("ru-RU", { month: "long", year: "numeric" });
    return result.charAt(0).toUpperCase() + result.slice(1);
}

function moodEmoji(rating) {
    if (rating == null) return "❓";
    if (rating >= 9) return "🤩";
    if (rating >= 8) return "😍";
    if (rating >= 7) return "😊";
    if (rating >= 6) return "🙂";
    if (rating >= 5) return "😐";
    if (rating >= 4) return "😕";
    if (rating >= 3) return "😟";
    if (rating >= 2) return "😢";
    if (rating >= 1) return "😭";
    return "💀";
}

function renderChipGroup(title, items, mapper) {
    if (!items || items.length === 0) return "";
    return `
        <div class="media-group">
            <div class="media-group-title">${title}</div>
            <div class="chips">
                ${items.map(item => `<span class="chip">${escapeHtml(mapper(item))}</span>`).join("")}
            </div>
        </div>
    `;
}

function renderMediaItems(items, renderItem) {
    if (!items || items.length === 0) {
        return `<div class="empty-state">Нет данных в этой категории.</div>`;
    }
    return `<div class="media-list">${items.map(renderItem).join("")}</div>`;
}

function detailLine(label, value) {
    if (value === undefined || value === null || value === "") {
        return null;
    }

    return { label, value };
}

function renderDetailLines(details) {
    const visibleDetails = details.filter(Boolean);
    if (visibleDetails.length === 0) return "";

    return `
        <dl class="meta-lines">
            ${visibleDetails.map(detail => `
                <div class="meta-row">
                    <dt>${escapeHtml(detail.label)}</dt>
                    <dd>${escapeHtml(detail.value)}</dd>
                </div>
            `).join("")}
        </dl>
    `;
}

function mediaCard({ title, poster, details = [], extra = "", className = "" }) {
    return `
        <article class="media-card-retro ${escapeHtml(className)}">
            <img class="media-poster-retro" src="${escapeHtml(poster || FALLBACK_COVER_URL)}" alt="${escapeHtml(title || "")}">
            <div class="media-meta-retro">
                <h3>${escapeHtml(title || "Без названия")}</h3>
                ${renderDetailLines(details)}
                ${extra}
            </div>
        </article>
    `;
}

function renderSongs(songs) {
    return renderMediaItems(songs, song => mediaCard({
        title: song.title,
        poster: song.coverUrl,
        className: "media-card-song",
        details: [
            detailLine("Исполнитель", song.artist),
            detailLine("Альбом", song.album)
        ],
        extra: song.previewUrl
            ? `<audio class="song-preview" src="${escapeHtml(song.previewUrl)}" controls preload="none"></audio>`
            : `<div class="meta-empty">Превью отсутствует</div>`
    }));
}

function renderMovies(movies) {
    return renderMediaItems(movies, movie => mediaCard({
        title: movie.title,
        poster: movie.posterUrl,
        details: [
            detailLine("Год", movie.releaseYear),
            detailLine("Режиссер", movie.director)
        ]
    }));
}

function renderSeries(series) {
    return renderMediaItems(series, show => mediaCard({
        title: show.title,
        poster: show.posterUrl,
        details: [
            detailLine("Создатель", show.creator)
        ]
    }));
}

function renderBooks(books) {
    return renderMediaItems(books, book => mediaCard({
        title: book.title,
        poster: book.coverUrl,
        details: [
            detailLine("Автор", book.author),
            detailLine("Издательство", book.publisher),
            detailLine("Страниц", book.pages)
        ]
    }));
}

function renderGames(games) {
    return renderMediaItems(games, game => mediaCard({
        title: game.title,
        poster: game.coverUrl,
        className: "media-card-game",
        details: [
            detailLine("Год", game.releaseYear),
            detailLine("Рейтинг", game.rating),
            detailLine("Платформа", game.platform),
            detailLine("Жанр", game.genre)
        ]
    }));
}

function normalizePhotoIndex(index) {
    const total = photoCarouselState.photos.length;
    if (total === 0) return 0;
    return (index + total) % total;
}

function getPhotoSlidePosition(index) {
    const total = photoCarouselState.photos.length;
    const activeIndex = photoCarouselState.activeIndex;

    if (index === activeIndex) return "active";
    if (total > 1 && index === normalizePhotoIndex(activeIndex - 1)) return "prev";
    if (total > 1 && index === normalizePhotoIndex(activeIndex + 1)) return "next";

    return "hidden";
}

function renderPhotos(photos) {
    if (!photos || photos.length === 0) {
        return `<div class="empty-state">Нет данных в этой категории.</div>`;
    }

    photoCarouselState.photos = photos;
    photoCarouselState.activeIndex = 0;

    return `
        <div class="photo-carousel ${photos.length === 1 ? "is-single" : ""}" id="photoCarousel">
            <div class="photo-carousel-stage">
                <button
                    type="button"
                    class="photo-carousel-btn photo-carousel-btn-prev"
                    onclick="movePhotoCarousel(-1)"
                    aria-label="Предыдущее фото"
                >
                    ‹
                </button>
                <div class="photo-carousel-stack" id="photoCarouselStack">
                    ${renderPhotoCarouselSlides()}
                </div>
                <button
                    type="button"
                    class="photo-carousel-btn photo-carousel-btn-next"
                    onclick="movePhotoCarousel(1)"
                    aria-label="Следующее фото"
                >
                    ›
                </button>
            </div>
            <div class="photo-carousel-caption">
                <div class="photo-carousel-counter" id="photoCarouselCounter">${renderPhotoCarouselCounter()}</div>
                <p id="photoCarouselDescription">${renderPhotoCarouselDescription()}</p>
            </div>
        </div>
    `;
}

function renderPhotoCarouselSlides() {
    return photoCarouselState.photos.map((photo, index) => {
        const position = getPhotoSlidePosition(index);
        const description = photo.description || `Фото ${index + 1}`;

        return `
            <button
                type="button"
                class="photo-carousel-slide is-${position}"
                onclick="setPhotoCarouselIndex(${index})"
                aria-label="${escapeHtml(description)}"
            >
                <img src="${escapeHtml(photo.filePath || FALLBACK_COVER_URL)}" alt="${escapeHtml(description)}">
            </button>
        `;
    }).join("");
}

function renderPhotoCarouselDescription() {
    const currentPhoto = photoCarouselState.photos[photoCarouselState.activeIndex];
    return escapeHtml(currentPhoto?.description || "Без описания");
}

function renderPhotoCarouselCounter() {
    const total = photoCarouselState.photos.length;
    if (total === 0) return "";
    return `${photoCarouselState.activeIndex + 1} / ${total}`;
}

function updatePhotoCarouselView() {
    const stack = document.getElementById("photoCarouselStack");
    const description = document.getElementById("photoCarouselDescription");
    const counter = document.getElementById("photoCarouselCounter");

    if (stack) stack.innerHTML = renderPhotoCarouselSlides();
    if (description) description.textContent = photoCarouselState.photos[photoCarouselState.activeIndex]?.description || "Без описания";
    if (counter) counter.textContent = renderPhotoCarouselCounter();
}

function setPhotoCarouselIndex(index) {
    photoCarouselState.activeIndex = normalizePhotoIndex(index);
    updatePhotoCarouselView();
}

function movePhotoCarousel(direction) {
    setPhotoCarouselIndex(photoCarouselState.activeIndex + direction);
}

function getPlaceCategoryLabel(category) {
    const labels = {
        city: "Город",
        cinema: "Кино",
        restaurant: "Ресторан",
        nature: "Природа",
        cafe: "Кафе",
        museum: "Музей",
        park: "Парк",
        trip: "Поездка",
        other: "Другое"
    };

    return labels[category] || labels.other;
}

function normalizePlaceCategory(category) {
    const allowedCategories = ["city", "cinema", "restaurant", "nature", "cafe", "museum", "park", "trip", "other"];
    return allowedCategories.includes(category) ? category : "other";
}

function formatVisitDate(dateStr) {
    if (!dateStr) return "";
    const date = new Date(`${dateStr}T00:00:00`);
    return date.toLocaleDateString("ru-RU", {
        day: "2-digit",
        month: "long"
    });
}

function safeMapUrl(url) {
    if (!url) return "";

    try {
        const parsedUrl = new URL(url);
        return ["http:", "https:"].includes(parsedUrl.protocol) ? parsedUrl.href : "";
    } catch {
        return "";
    }
}

function buildPlaceMapUrl(place) {
    const explicitUrl = safeMapUrl(place.mapUrl);
    if (explicitUrl) return explicitUrl;

    if (place.latitude == null || place.longitude == null) {
        return "";
    }

    return `https://www.openstreetmap.org/?mlat=${encodeURIComponent(place.latitude)}&mlon=${encodeURIComponent(place.longitude)}#map=16/${encodeURIComponent(place.latitude)}/${encodeURIComponent(place.longitude)}`;
}

function renderPlaces(places) {
    if (!places || places.length === 0) {
        return `<div class="empty-state">Нет данных в этой категории.</div>`;
    }

    return `
        <div class="place-board-list">
            ${places.map(place => {
                const safeCategory = normalizePlaceCategory(place.category || "other");
                const mapUrl = buildPlaceMapUrl(place);

                return `
                <article class="place-memory-card place-category-${safeCategory}">
                    <div class="place-category">${escapeHtml(getPlaceCategoryLabel(safeCategory))}</div>
                    <h3>${escapeHtml(place.name || "Место")}</h3>
                    <div class="place-meta">
                        ${place.visitDate ? `<span>${escapeHtml(formatVisitDate(place.visitDate))}</span>` : ""}
                        ${place.locationText ? `<span>${escapeHtml(place.locationText)}</span>` : ""}
                    </div>
                    ${place.notes ? `<p>${escapeHtml(place.notes)}</p>` : ""}
                    ${
                        mapUrl
                            ? `<a class="place-map-link" href="${escapeHtml(mapUrl)}" target="_blank" rel="noopener noreferrer">Открыть на карте</a>`
                            : ""
                    }
                </article>
            `;
            }).join("")}
        </div>
    `;
}

function renderMonthEntry(entry) {
    const safeThoughts = escapeHtml(entry.thoughts || "В этом месяце вы ничего не записали.");
    const mood = entry.moodRating;

    monthTitle.textContent = `Архив: ${formatMonthLabel(entry.month)}`;

    monthContent.innerHTML = `
        <div class="month-layout">
            <section class="panel panel-main">
                <div class="mood-line">${moodEmoji(mood)} ${mood ?? "?"}/10</div>
                <div class="thoughts">${safeThoughts}</div>
            </section>

            <section class="panel"><h2>Песни</h2>${renderSongs(entry.songs || [])}</section>
            <section class="panel"><h2>Фильмы</h2>${renderMovies(entry.movies || [])}</section>
            <section class="panel"><h2>Сериалы</h2>${renderSeries(entry.series || [])}</section>
            <section class="panel"><h2>Книги</h2>${renderBooks(entry.books || [])}</section>
            <section class="panel"><h2>Игры</h2>${renderGames(entry.games || [])}</section>
            <section class="panel"><h2>Места</h2>${renderPlaces(entry.places || [])}</section>
            <section class="panel panel-photos">${renderPhotos(entry.photos || [])}</section>

        </div>
    `;
    const audioElements = monthContent.querySelectorAll(".song-preview");
    audioElements.forEach(audio => {
        audio.addEventListener("play", () => {
            if (currentPreviewAudio && currentPreviewAudio !== audio) {
                currentPreviewAudio.pause();
                currentPreviewAudio.currentTime = 0;
            }
            currentPreviewAudio = audio;
        });
        audio.addEventListener("ended", () => {
            if (currentPreviewAudio === audio) {
                currentPreviewAudio = null;
            }
        });
        audio.addEventListener("pause", () => {
            if (currentPreviewAudio === audio && audio.ended === false) {
                currentPreviewAudio = null;
            }
        });
    });
}

function renderError(message) {
    monthTitle.textContent = "Ошибка";
    monthContent.innerHTML = `<div class="empty-state">${escapeHtml(message)}</div>`;
}

async function loadMonth() {
    if (!monthParam) {
        renderError("Месяц не передан в ссылке.");
        return;
    }

    monthTitle.textContent = `Архив: ${formatMonthLabel(monthParam)}`;
    monthContent.innerHTML = `<div class="empty-state">Загрузка записи...</div>`;

    try {
        const response = await authFetch(`${GET_ENTRY_URL}?month=${encodeURIComponent(monthParam)}`);
        if (!response.ok) {
            renderError("Не удалось загрузить запись за выбранный месяц.");
            return;
        }
        const data = await response.json();
        renderMonthEntry(data);
    } catch (error) {
        renderError("Ошибка сети при загрузке записи.");
    }
}

loadMonth();
