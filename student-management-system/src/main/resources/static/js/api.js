async function api(path, options = {}) {
    const token = localStorage.getItem("token");
    const headers = { "Content-Type": "application/json" };
    if (token) headers["Authorization"] = "Bearer " + token;

    const response = await fetch(path, { ...options, headers });

    if (response.status === 401 && !path.startsWith("/api/auth/")) {
        localStorage.clear();
        window.location.href = "/index.html";
        return null;
    }

    let data = null;
    const text = await response.text();
    if (text) { try { data = JSON.parse(text); } catch (e) { data = null; } }

    if (!response.ok) {
        const message = (data && data.message) || "Request failed (" + response.status + ")";
        throw new Error(message);
    }
    return data;
}

function renderTable(container, columns, rows) {
    container.textContent = "";
    if (!rows || rows.length === 0) {
        container.textContent = "No records found.";
        return;
    }
    const table = document.createElement("table");
    const head = table.insertRow();
    columns.forEach(c => {
        const th = document.createElement("th");
        th.textContent = c.label;
        head.appendChild(th);
    });
    rows.forEach(row => {
        const tr = table.insertRow();
        columns.forEach(c => {
            const td = tr.insertCell();
            td.textContent = c.value(row);
        });
    });
    container.appendChild(table);
}