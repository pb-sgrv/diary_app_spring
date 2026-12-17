let currentAudio = null;
let fadeInterval = null;
let activeAudioId = 0;
let audioUnlocked = false;

let entriesByYear = new Map();
let orderedYears = [];
let selectedYear = null;
let timelineCurveRaf = null;
let resizeDebounceTimer = null;
let lastCurveSize = { width: 0, height: 0 };

const audioToggle = document.getElementById("audioToggle");
const yearTimeline = document.getElementById("yearTimeline");
const monthGrid = document.getElementById("monthGrid");
const monthsTitle = document.getElementById("monthsTitle");
const monthsCount = document.getElementById("monthsCount");

audioToggle.addEventListener("click", () => {
    audioUnlocked = !audioUnlocked;

    if (audioUnlocked) {
        audioToggle.textContent = "🔊";
        audioToggle.classList.add("active");
    } else {
        audioToggle.textContent = "🔇";
        audioToggle.classList.remove("active");
        stopPreview();
    }
});

function stopPreview() {
    if (!currentAudio) return;

    const audioToStop = currentAudio;
    const myId = activeAudioId;

    clearInterval(fadeInterval);

    let volume = audioToStop.volume;

    fadeInterval = setInterval(() => {
        if (myId !== activeAudioId) {
            clearInterval(fadeInterval);
            return;
        }

        volume -= 0.05;

        if (volume <= 0) {
            clearInterval(fadeInterval);
            audioToStop.pause();
            audioToStop.currentTime = 0;

            if (currentAudio === audioToStop) {
                currentAudio = null;
            }
            return;
        }

        audioToStop.volume = volume;
    }, 30);
}

function playPreview(url) {
    if (!url || !audioUnlocked) return;

    activeAudioId++;

    if (currentAudio) {
        currentAudio.pause();
        currentAudio.currentTime = 0;
    }

    clearInterval(fadeInterval);

    const audio = new Audio(url);
    currentAudio = audio;
    audio.volume = 0;
    audio.play().catch(() => {});

    let volume = 0;
    const myId = activeAudioId;

    fadeInterval = setInterval(() => {
        if (myId !== activeAudioId) {
            clearInterval(fadeInterval);
            audio.pause();
            return;
        }

        volume += 0.05;

        if (volume >= 0.5) {
            volume = 0.5;
            clearInterval(fadeInterval);
        }

        audio.volume = volume;
    }, 30);
}

function getSeason(monthStr) {
    const month = parseInt(monthStr.split("-")[1], 10);

    if ([12, 1, 2].includes(month)) return "winter";
    if ([3, 4, 5].includes(month)) return "spring";
    if ([6, 7, 8].includes(month)) return "summer";
    return "autumn";
}

function formatMonth(monthStr) {
    if (!monthStr) return "Неизвестно";

    const [year, month] = monthStr.split("-");
    const date = new Date(year, month - 1);
    const result = date.toLocaleString("ru-RU", { month: "long", year: "numeric" });
    return result.charAt(0).toUpperCase() + result.slice(1);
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

function getPreviewSong(entry) {
    return entry.songs?.[0]?.previewUrl || null;
}

function monthToSortableNumber(monthStr) {
    const [year, month] = monthStr.split("-").map(Number);
    return year * 100 + month;
}

function buildTimelineData(entries) {
    entriesByYear = new Map();

    entries.forEach(entry => {
        const [year] = (entry.month || "").split("-");
        if (!year) return;

        if (!entriesByYear.has(year)) {
            entriesByYear.set(year, []);
        }
        entriesByYear.get(year).push(entry);
    });

    for (const year of entriesByYear.keys()) {
        const yearEntries = entriesByYear.get(year);
        // CHANGED: месяцы внутри года в привычном порядке (январь -> декабрь)
        yearEntries.sort((a, b) => monthToSortableNumber(a.month) - monthToSortableNumber(b.month));
    }

    // CHANGED: годы слева направо в порядке возрастания
    orderedYears = Array.from(entriesByYear.keys())
        .sort((a, b) => Number(a) - Number(b));
}

function renderYearTimeline() {
    yearTimeline.innerHTML = "";

    if (!orderedYears.length) {
        const empty = document.createElement("div");
        empty.className = "empty-state";
        empty.textContent = "Пока нет годов для отображения.";
        yearTimeline.appendChild(empty);
        scheduleTimelineCurveDraw();
        return;
    }

    orderedYears.forEach(year => {
        const yearButton = document.createElement("button");
        yearButton.className = "year-node";
        yearButton.dataset.year = year;
        if (year === selectedYear) {
            yearButton.classList.add("active");
        }
        yearButton.type = "button";
        yearButton.innerHTML = `<span class="year-label">${year}</span>`;
        yearButton.onclick = () => {
            selectYear(year);
        };
        yearTimeline.appendChild(yearButton);
    });

    applyYearNodeOffsets();
    scheduleTimelineCurveDraw();
}

function setActiveYearNode(year) {
    const nodes = yearTimeline.querySelectorAll(".year-node");
    nodes.forEach(node => {
        node.classList.toggle("active", node.dataset.year === year);
    });
}


function getWaveMetrics(height) {
    return {
        baseY: Math.max(64, Math.min(height - 24, 82)),
        ampA: Math.max(13, height * 0.085),
        ampB: Math.max(6, height * 0.04),
        freqA: 0.016,
        freqB: 0.039,
        phaseB: 1.4
    };
}

function waveYAtX(x, height) {
    const wave = getWaveMetrics(height);
    return (
        wave.baseY +
        Math.sin(x * wave.freqA) * wave.ampA +
        Math.sin(x * wave.freqB + wave.phaseB) * wave.ampB
    );
}

function applyYearNodeOffsets() {
    const nodes = Array.from(yearTimeline.querySelectorAll(".year-node"));
    if (!nodes.length) return;

    const height = yearTimeline.clientHeight;

    nodes.forEach(node => {
        const centerX = node.offsetLeft + node.offsetWidth / 2;
        const currentCenterY = node.offsetTop + node.offsetHeight / 2;
        const targetCenterY = waveYAtX(centerX, height);
        const offset = Math.round(targetCenterY - currentCenterY);
        node.style.setProperty("--node-offset-y", `${offset}px`);
    });
}

function buildWavePath(width, height) {
    const wave = getWaveMetrics(height);
    const step = 18;

    let d = `M 0 ${waveYAtX(0, height).toFixed(2)}`;

    for (let x = 0; x <= width; x += step) {
        const y =
            wave.baseY +
            Math.sin(x * wave.freqA) * wave.ampA +
            Math.sin(x * wave.freqB + wave.phaseB) * wave.ampB;
        d += ` L ${x.toFixed(2)} ${y.toFixed(2)}`;
    }

    if (width % step !== 0) {
        const y =
            wave.baseY +
            Math.sin(width * wave.freqA) * wave.ampA +
            Math.sin(width * wave.freqB + wave.phaseB) * wave.ampB;
        d += ` L ${width.toFixed(2)} ${y.toFixed(2)}`;
    }

    return d;
}

function drawTimelineCurve() {
    yearTimeline.querySelector(".timeline-svg")?.remove();

    const svgNS = "http://www.w3.org/2000/svg";
    const width = Math.max(yearTimeline.scrollWidth, yearTimeline.clientWidth);
    const height = yearTimeline.clientHeight;
    lastCurveSize = { width, height };
    const pathData = buildWavePath(width, height);

    const svg = document.createElementNS(svgNS, "svg");
    svg.setAttribute("class", "timeline-svg");
    svg.setAttribute("width", String(width));
    svg.setAttribute("height", String(height));
    svg.setAttribute("viewBox", `0 0 ${width} ${height}`);

    const defs = document.createElementNS(svgNS, "defs");
    const pearlGradient = document.createElementNS(svgNS, "linearGradient");
    pearlGradient.setAttribute("id", "timelinePearlGradient");
    pearlGradient.setAttribute("x1", "0%");
    pearlGradient.setAttribute("y1", "0%");
    pearlGradient.setAttribute("x2", "100%");
    pearlGradient.setAttribute("y2", "0%");

    const pearlStops = [
        { offset: "0%", color: "#8ce9ff" },
        { offset: "18%", color: "#baf8ff" },
        { offset: "35%", color: "#e8deff" },
        { offset: "52%", color: "#9df0ff" },
        { offset: "70%", color: "#f8e8ff" },
        { offset: "86%", color: "#a6f3ff" },
        { offset: "100%", color: "#8de6ff" }
    ];

    pearlStops.forEach(stopData => {
        const stop = document.createElementNS(svgNS, "stop");
        stop.setAttribute("offset", stopData.offset);
        stop.setAttribute("stop-color", stopData.color);
        pearlGradient.appendChild(stop);
    });
    defs.appendChild(pearlGradient);

    const glowGradient = document.createElementNS(svgNS, "linearGradient");
    glowGradient.setAttribute("id", "timelinePearlGlowGradient");
    glowGradient.setAttribute("x1", "0%");
    glowGradient.setAttribute("y1", "0%");
    glowGradient.setAttribute("x2", "100%");
    glowGradient.setAttribute("y2", "0%");

    const glowStops = [
        { offset: "0%", color: "rgba(145, 236, 255, 0.75)" },
        { offset: "50%", color: "rgba(248, 230, 255, 0.96)" },
        { offset: "100%", color: "rgba(153, 240, 255, 0.78)" }
    ];

    glowStops.forEach(stopData => {
        const stop = document.createElementNS(svgNS, "stop");
        stop.setAttribute("offset", stopData.offset);
        stop.setAttribute("stop-color", stopData.color);
        glowGradient.appendChild(stop);
    });
    defs.appendChild(glowGradient);

    svg.appendChild(defs);

    const basePath = document.createElementNS(svgNS, "path");
    basePath.setAttribute("class", "timeline-base-path");
    basePath.setAttribute("d", pathData);
    basePath.setAttribute("stroke", "url(#timelinePearlGradient)");

    const glowPath = document.createElementNS(svgNS, "path");
    glowPath.setAttribute("class", "timeline-glow-path");
    glowPath.setAttribute("d", pathData);
    glowPath.setAttribute("stroke", "url(#timelinePearlGlowGradient)");

    svg.appendChild(basePath);
    svg.appendChild(glowPath);
    yearTimeline.prepend(svg);
}

function scheduleTimelineCurveDraw() {
    if (timelineCurveRaf !== null) {
        cancelAnimationFrame(timelineCurveRaf);
    }
    timelineCurveRaf = requestAnimationFrame(() => {
        drawTimelineCurve();
        timelineCurveRaf = null;
    });
}

function renderMonthsOfYear(year) {
    const entries = entriesByYear.get(year) || [];
    monthGrid.innerHTML = "";

    monthsTitle.textContent = `Месяцы ${year}`;
    monthsCount.textContent = `Записей: ${entries.length}`;

    if (!entries.length) {
        monthGrid.innerHTML = `<div class="empty-state">За ${year} год записей пока нет.</div>`;
        return;
    }

    entries.forEach(entry => {
        const season = getSeason(entry.month);
        const card = document.createElement("div");
        card.className = `month-card season-${season}`;

        const previewSong = getPreviewSong(entry);

        card.innerHTML = `
            <div class="month-title">${formatMonth(entry.month)}</div>
            <div class="mood">
                ${getMoodEmoji(entry.moodRating)}
                <span>${entry.moodRating ?? "?"}/10</span>
            </div>
            <div class="thoughts"></div>
        `;
        card.querySelector(".thoughts").textContent = entry.thoughts || "Нет заметок";

        card.addEventListener("mouseenter", () => {
            playPreview(previewSong);
            card.classList.add("playing");
        });

        card.addEventListener("mouseleave", () => {
            stopPreview();
            card.classList.remove("playing");
        });

        card.onclick = () => {
            // CHANGED: переход в отдельную страницу просмотра выбранного месяца
            window.location.href = `month-page.html?month=${encodeURIComponent(entry.month)}`;
        };

        monthGrid.appendChild(card);
    });
}

function selectYear(year) {
    if (year === selectedYear) {
        return;
    }

    const previousYear = selectedYear;
    selectedYear = year;
    setActiveYearNode(year);
    renderMonthsOfYear(year);
    animateTimelineBranch(previousYear, year);

    const activeNode = yearTimeline.querySelector(`.year-node[data-year="${year}"]`);
    if (activeNode) {
        activeNode.scrollIntoView({
            behavior: "smooth",
            block: "nearest",
            inline: "center"
        });
    }
}

async function loadMonths() {
    yearTimeline.innerHTML = `<div class="empty-state">Загрузка линии времени...</div>`;
    monthGrid.innerHTML = `<div class="empty-state">Загрузка записей...</div>`;
    monthsTitle.textContent = "Месяцы";
    monthsCount.textContent = "";

    try {
        const response = await authFetch("/month-entry/get-all");

        if (!response.ok) {
            yearTimeline.innerHTML = `<div class="empty-state">Не удалось загрузить годы.</div>`;
            monthGrid.innerHTML = `<div class="empty-state">Ошибка загрузки записей.</div>`;
            return;
        }

        const data = await response.json();

        if (!data.length) {
            yearTimeline.innerHTML = `<div class="empty-state">Записей пока нет.</div>`;
            monthGrid.innerHTML = `<div class="empty-state">Добавьте первую запись, и она появится здесь.</div>`;
            monthsTitle.textContent = "Месяцы";
            monthsCount.textContent = "Записей: 0";
            return;
        }

        buildTimelineData(data);

        // CHANGED: при возрастающем списке выбираем самый свежий год
        selectedYear = orderedYears[orderedYears.length - 1];
        renderYearTimeline();
        renderMonthsOfYear(selectedYear);
    } catch (error) {
        console.error(error);
        yearTimeline.innerHTML = `<div class="empty-state">Ошибка сети при загрузке лет.</div>`;
        monthGrid.innerHTML = `<div class="empty-state">Ошибка сети при загрузке записей.</div>`;
    }
}

loadMonths();
window.addEventListener("resize", () => {
    // CHANGED: debounce resize и перерисовка только при фактическом изменении размеров
    if (resizeDebounceTimer) {
        clearTimeout(resizeDebounceTimer);
    }
    resizeDebounceTimer = setTimeout(() => {
        const width = Math.max(yearTimeline.scrollWidth, yearTimeline.clientWidth);
        const height = yearTimeline.clientHeight;
        if (width !== lastCurveSize.width || height !== lastCurveSize.height) {
            applyYearNodeOffsets();
            scheduleTimelineCurveDraw();
        }
    }, 120);
});
