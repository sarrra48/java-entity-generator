<<<<<<< HEAD
const API_URL = "http://localhost:8080/api";

const form = document.getElementById("form");
const nameInput = document.getElementById("aggregateName");
const idTypeSelect = document.getElementById("idType");
const fieldsContainer = document.getElementById("fields");
const errorBox = document.getElementById("error");
const output = document.getElementById("out");
const copyButton = document.getElementById("copy");
const addButton = document.getElementById("addField");
const generateButton = document.getElementById("generate");
const healthBadge = document.getElementById("health");

const ID_TYPES = ["UUID", "Long", "Integer", "String"];
let fieldTypes = [];

async function callApi(path, options) {
    let response;
    try {
        response = await fetch(API_URL + path, options);
    } catch {
        throw new Error("Serveur injoignable. Vérifiez que le backend tourne sur le port 8080.");
    }

    const body = await response.json().catch(() => null);
    if (!response.ok || body === null) {
        throw new Error(body?.message ?? `Erreur HTTP ${response.status}`);
    }
    return body;
}

function createSelect(values) {
    const select = document.createElement("select");
    values.forEach(value => select.add(new Option(value, value)));
    return select;
}

function addField() {
    const row = document.createElement("div");
    row.className = "field-row";

    const name = document.createElement("input");
    name.type = "text";
    name.placeholder = "nomAttribut";
    name.setAttribute("aria-label", "Nom de l'attribut");

    const type = createSelect(fieldTypes);
    type.setAttribute("aria-label", "Type de l'attribut");

    const remove = document.createElement("button");
    remove.type = "button";
    remove.textContent = "✕";
    remove.setAttribute("aria-label", "Supprimer l'attribut");
    remove.addEventListener("click", () => row.remove());

    row.append(name, type, remove);
    fieldsContainer.append(row);
    name.focus();
}

function buildRequest() {
    const fields = [...fieldsContainer.querySelectorAll(".field-row")].map(row => ({
        name: row.querySelector("input").value.trim(),
        type: row.querySelector("select").value
    }));

    return {
        aggregateName: nameInput.value.trim(),
        idType: idTypeSelect.value,
        fields
    };
}

function showError(message) {
    errorBox.textContent = message;
    errorBox.hidden = !message;
}

async function generateEntity(event) {
    event.preventDefault();
    showError("");
    generateButton.disabled = true;

    try {
        const result = await callApi("/entities/generate", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(buildRequest())
        });
        output.textContent = result.generatedCode;
        copyButton.disabled = false;
    } catch (error) {
        // On efface l'ancien résultat : il ne correspond plus au formulaire.
        output.textContent = "// Aucun code généré.";
        copyButton.disabled = true;
        showError(error.message);
    } finally {
        generateButton.disabled = false;
    }
}

async function copyCode() {
    try {
        await navigator.clipboard.writeText(output.textContent);
        copyButton.textContent = "Copié ✓";
    } catch {
        // Presse-papiers refusé : on sélectionne le code pour un Ctrl+C manuel.
        window.getSelection().selectAllChildren(output);
        copyButton.textContent = "Ctrl+C pour copier";
    }
    setTimeout(() => (copyButton.textContent = "Copier"), 2000);
}

async function init() {
    addButton.disabled = true;
    generateButton.disabled = true;

    try {
        await callApi("/health");
        fieldTypes = await callApi("/entities/field-types");

        ID_TYPES.filter(type => fieldTypes.includes(type))
            .forEach(type => idTypeSelect.add(new Option(type, type)));

        healthBadge.textContent = "API connectée";
        healthBadge.className = "badge up";
        addButton.disabled = false;
        generateButton.disabled = false;
    } catch (error) {
        healthBadge.textContent = "API hors ligne";
        healthBadge.className = "badge down";
        showError(error.message + " Rechargez la page ensuite.");
    }
}

form.addEventListener("submit", generateEntity);
addButton.addEventListener("click", addField);
copyButton.addEventListener("click", copyCode);
init();
=======
const API_URL = "http://localhost:8080/api";
const HISTORY_URL = "http://localhost:8081/api";

const form = document.getElementById("form");
const nameInput = document.getElementById("entityName");
const idTypeSelect = document.getElementById("idType");
const fieldsContainer = document.getElementById("fields");
const errorBox = document.getElementById("error");
const output = document.getElementById("out");
const copyButton = document.getElementById("copy");
const addButton = document.getElementById("addField");
const generateButton = document.getElementById("generate");
const healthBadge = document.getElementById("health");
const historyStatus = document.getElementById("historyStatus");
const historyTable = document.getElementById("historyTable");
const historyRows = document.getElementById("historyRows");
const refreshButton = document.getElementById("refreshHistory");

const ID_TYPES = ["UUID", "Long", "Integer", "String"];
let fieldTypes = [];

async function callApi(path, options) {
    let response;
    try {
        response = await fetch(API_URL + path, options);
    } catch {
        throw new Error("Serveur injoignable. Vérifiez que le backend tourne sur le port 8080.");
    }

    const body = await response.json().catch(() => null);
    if (!response.ok || body === null) {
        throw new Error(body?.message ?? `Erreur HTTP ${response.status}`);
    }
    return body;
}

function createSelect(values) {
    const select = document.createElement("select");
    values.forEach(value => select.add(new Option(value, value)));
    return select;
}

function addField() {
    const row = document.createElement("div");
    row.className = "field-row";

    const name = document.createElement("input");
    name.type = "text";
    name.placeholder = "nomAttribut";
    name.setAttribute("aria-label", "Nom de l'attribut");

    const type = createSelect(fieldTypes);
    type.setAttribute("aria-label", "Type de l'attribut");

    const remove = document.createElement("button");
    remove.type = "button";
    remove.textContent = "✕";
    remove.setAttribute("aria-label", "Supprimer l'attribut");
    remove.addEventListener("click", () => row.remove());

    row.append(name, type, remove);
    fieldsContainer.append(row);
    name.focus();
}

function buildRequest() {
    const fields = [...fieldsContainer.querySelectorAll(".field-row")].map(row => ({
        name: row.querySelector("input").value.trim(),
        type: row.querySelector("select").value
    }));

    return {
        entityName: nameInput.value.trim(),
        idType: idTypeSelect.value,
        fields
    };
}

function showError(message) {
    errorBox.textContent = message;
    errorBox.hidden = !message;
}

async function generateEntity(event) {
    event.preventDefault();
    showError("");
    generateButton.disabled = true;

    try {
        const result = await callApi("/entities/generate", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(buildRequest())
        });
        output.textContent = result.generatedCode;
        copyButton.disabled = false;
        refreshHistorySoon();
    } catch (error) {
        // On efface l'ancien résultat : il ne correspond plus au formulaire.
        output.textContent = "// Aucun code généré.";
        copyButton.disabled = true;
        showError(error.message);
    } finally {
        generateButton.disabled = false;
    }
}

async function copyCode() {
    try {
        await navigator.clipboard.writeText(output.textContent);
        copyButton.textContent = "Copié ✓";
    } catch {
        // Presse-papiers refusé : on sélectionne le code pour un Ctrl+C manuel.
        window.getSelection().selectAllChildren(output);
        copyButton.textContent = "Ctrl+C pour copier";
    }
    setTimeout(() => (copyButton.textContent = "Copier"), 2000);
}

function historyRow(entry) {
    const row = document.createElement("tr");
    const date = new Date(entry.generatedAt).toLocaleString("fr-FR");
    const status = entry.status === "SUCCESS" ? "Réussie" : entry.status;

    [entry.entityName, entry.idType, date, status].forEach(value => {
        row.insertCell().textContent = value;
    });
    return row;
}

function showHistoryStatus(message, failed = false) {
    historyStatus.textContent = message;
    historyStatus.hidden = !message;
    historyStatus.classList.toggle("failed", failed);
}

let historyRequest = 0;

async function loadHistory() {
    const current = ++historyRequest;
    let entries;
    try {
        const response = await fetch(HISTORY_URL + "/history");
        if (!response.ok) {
            throw new Error();
        }
        entries = await response.json();
    } catch {
        if (current === historyRequest) {
            historyTable.hidden = true;
            showHistoryStatus(
                "Historique indisponible. Vérifiez que history-service tourne sur le port 8081, puis actualisez.",
                true);
        }
        return;
    }

    // Une réponse plus ancienne ne doit pas remplacer une plus récente.
    if (current !== historyRequest) {
        return;
    }
    historyRows.replaceChildren(...entries.map(historyRow));
    historyTable.hidden = entries.length === 0;
    showHistoryStatus(entries.length === 0 ? "Aucune Entity générée pour le moment." : "");
}

// L'historique est alimenté par Kafka, donc avec un léger décalage : on relit plusieurs fois.
function refreshHistorySoon() {
    [500, 2000, 5000].forEach(delay => setTimeout(loadHistory, delay));
}

async function init() {
    addButton.disabled = true;
    generateButton.disabled = true;

    try {
        await callApi("/health");
        fieldTypes = await callApi("/entities/field-types");

        ID_TYPES.filter(type => fieldTypes.includes(type))
            .forEach(type => idTypeSelect.add(new Option(type, type)));

        healthBadge.textContent = "API connectée";
        healthBadge.className = "badge up";
        addButton.disabled = false;
        generateButton.disabled = false;
    } catch (error) {
        healthBadge.textContent = "API hors ligne";
        healthBadge.className = "badge down";
        showError(error.message + " Rechargez la page ensuite.");
    }
}

form.addEventListener("submit", generateEntity);
addButton.addEventListener("click", addField);
copyButton.addEventListener("click", copyCode);
refreshButton.addEventListener("click", loadHistory);
init();
loadHistory();
>>>>>>> feature/domain-core
