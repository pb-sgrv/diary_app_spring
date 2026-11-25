const GBOOKS_API_URL = "http://localhost/gbooks/search";

const form = document.getElementById("searchForm");
const resultsContainer = document.getElementById("results");

form.addEventListener("submit", async (e) => {
    e.preventDefault();
    const query = document.getElementById("query").value.trim();
    if (!query) return;

    resultsContainer.innerHTML = "Загрузка...";
    console.log(query);
    try {
        const response = await authFetch(`${GBOOKS_API_URL}?query=` + encodeURIComponent(query));
        if (!response.ok) {
            resultsContainer.innerHTML = "Ошибка при загрузке книг";
            return;
        }

        const books = await response.json();
        resultsContainer.innerHTML = "";

        if (books.length === 0) {
            resultsContainer.innerHTML = "Книги не найдены";
            return;
        }

        books.forEach(book => {
            const card = document.createElement("div");
            card.className = "book-card";

            const img = document.createElement("img");
            img.src = book.coverUrl;
            img.alt = book.title;

            const title = document.createElement("div");
            title.className = "book-title";
            title.textContent = book.title;

            const author = document.createElement("div");
            author.className = "book-author";
            author.textContent = book.author;

            card.appendChild(img);
            card.appendChild(title);
            card.appendChild(author);
            resultsContainer.appendChild(card);
        });

    } catch (error) {
        resultsContainer.innerHTML = "Ошибка сети";
        console.error(error);
    }
});