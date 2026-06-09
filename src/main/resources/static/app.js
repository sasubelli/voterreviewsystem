const state = {
  lastIngestion: null,
  dashboard: null,
  comparison: null
};

const ids = [
  "connectionState",
  "uploadForm",
  "compareForm",
  "fileInput",
  "fileName",
  "oldListInput",
  "newListInput",
  "oldListName",
  "newListName",
  "revisionCycleYear",
  "processedRecords",
  "additions",
  "deletions",
  "modifications",
  "oldRecords",
  "newRecords",
  "compareAdditions",
  "compareDeletions",
  "compareModifications",
  "unchangedRecords",
  "changeCount",
  "comparisonTable",
  "acCode",
  "boothNumber",
  "refreshDashboard",
  "confirmedDuplicates",
  "suspectedDeceased",
  "highRiskModifications",
  "duplicateBar",
  "deceasedBar",
  "modificationBar",
  "recordCount",
  "recordsTable"
];

const ui = Object.fromEntries(ids.map((id) => [id, document.getElementById(id)]));

ui.fileInput.addEventListener("change", () => {
  ui.fileName.textContent = ui.fileInput.files[0]?.name || "Choose CSV file";
});

ui.oldListInput.addEventListener("change", () => {
  ui.oldListName.textContent = ui.oldListInput.files[0]?.name || "Old list CSV";
});

ui.newListInput.addEventListener("change", () => {
  ui.newListName.textContent = ui.newListInput.files[0]?.name || "New list CSV";
});

ui.uploadForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  const file = ui.fileInput.files[0];
  if (!file) return;

  setBusy(true, "Uploading");
  try {
    const body = new FormData();
    body.append("revisionCycleYear", ui.revisionCycleYear.value);
    body.append("file", file);

    const response = await fetch("/api/internal/revisions/ingest", {
      method: "POST",
      body
    });
    assertOk(response);
    state.lastIngestion = await response.json();
    renderIngestion(state.lastIngestion);
    hydrateSelectors(state.lastIngestion);
    await refreshDashboard();
    setStatus("Updated");
  } catch (error) {
    setStatus(error.message);
  } finally {
    setBusy(false);
  }
});

ui.compareForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  const oldList = ui.oldListInput.files[0];
  const newList = ui.newListInput.files[0];
  if (!oldList || !newList) return;

  setBusy(true, "Comparing");
  try {
    const body = new FormData();
    body.append("oldList", oldList);
    body.append("newList", newList);

    const response = await fetch("/api/internal/revisions/compare", {
      method: "POST",
      body
    });
    assertOk(response);
    state.comparison = await response.json();
    renderComparison(state.comparison);
    setStatus("Compared");
  } catch (error) {
    setStatus(error.message);
  } finally {
    setBusy(false);
  }
});

ui.refreshDashboard.addEventListener("click", refreshDashboard);
ui.acCode.addEventListener("change", refreshDashboard);
ui.boothNumber.addEventListener("change", refreshDashboard);

hydrateSelectors({ acCodes: [], boothNumbers: [] });

function renderIngestion(result) {
  ui.processedRecords.textContent = result.processedRecords ?? 0;
  ui.additions.textContent = result.additions ?? 0;
  ui.deletions.textContent = result.deletions ?? 0;
  ui.modifications.textContent = result.modifications ?? 0;
}

function renderComparison(payload) {
  const summary = payload.summary || {};
  ui.oldRecords.textContent = summary.oldRecords ?? 0;
  ui.newRecords.textContent = summary.newRecords ?? 0;
  ui.compareAdditions.textContent = summary.additions ?? 0;
  ui.compareDeletions.textContent = summary.deletions ?? 0;
  ui.compareModifications.textContent = summary.modifications ?? 0;
  ui.unchangedRecords.textContent = summary.unchanged ?? 0;
  renderComparisonRows(payload.changes || []);
}

function renderComparisonRows(changes) {
  ui.comparisonTable.replaceChildren();
  ui.changeCount.textContent = `${changes.length} changes`;
  if (changes.length === 0) {
    const row = document.createElement("tr");
    row.innerHTML = `<td colspan="5" class="empty">No add, delete, or modification differences found.</td>`;
    ui.comparisonTable.append(row);
    return;
  }

  for (const change of changes) {
    const row = document.createElement("tr");
    row.append(
      cell(change.voterId),
      changeTypeCell(change.changeType),
      cell(change.fullName || change.epicNumber || ""),
      cell(change.reason),
      differencesCell(change.differences || [])
    );
    ui.comparisonTable.append(row);
  }
}

function changeTypeCell(changeType) {
  const td = document.createElement("td");
  const kind = changeType === "ADDITION" ? "addition" : changeType === "DELETION" ? "deletion" : "modification";
  td.append(flag(changeType, kind));
  return td;
}

function differencesCell(differences) {
  const td = document.createElement("td");
  const list = document.createElement("div");
  list.className = "diff-list";
  for (const difference of differences) {
    const item = document.createElement("div");
    item.className = "diff-item";
    item.textContent = `${difference.field}: ${difference.oldValue ?? "blank"} -> ${difference.newValue ?? "blank"}`;
    list.append(item);
  }
  td.append(list);
  return td;
}

function hydrateSelectors(result) {
  setOptions(ui.acCode, result.acCodes, "AC");
  setOptions(ui.boothNumber, result.boothNumbers, "Booth");
}

function setOptions(select, values, placeholder) {
  const current = select.value;
  select.replaceChildren();
  if (!values || values.length === 0) {
    select.append(new Option(`Select ${placeholder}`, ""));
    return;
  }
  for (const value of values) {
    select.append(new Option(value, value));
  }
  if (values.includes(current)) {
    select.value = current;
  }
}

async function refreshDashboard() {
  const acCode = ui.acCode.value;
  const boothNumber = ui.boothNumber.value;
  if (!acCode || !boothNumber) return;

  setBusy(true, "Loading");
  try {
    const response = await fetch(`/api/public/dashboard?acCode=${encodeURIComponent(acCode)}&boothNumber=${encodeURIComponent(boothNumber)}`);
    assertOk(response);
    state.dashboard = await response.json();
    renderDashboard(state.dashboard);
    setStatus("Ready");
  } catch (error) {
    setStatus(error.message);
  } finally {
    setBusy(false);
  }
}

function renderDashboard(payload) {
  const summary = payload.summary || {};
  const total = Math.max(summary.totalRecords || 0, 1);
  ui.confirmedDuplicates.textContent = summary.confirmedDuplicates || 0;
  ui.suspectedDeceased.textContent = summary.suspectedDeceased || 0;
  ui.highRiskModifications.textContent = summary.highRiskModifications || 0;
  ui.duplicateBar.style.width = percent(summary.confirmedDuplicates, total);
  ui.deceasedBar.style.width = percent(summary.suspectedDeceased, total);
  ui.modificationBar.style.width = percent(summary.highRiskModifications, total);
  ui.recordCount.textContent = `${summary.totalRecords || 0} records`;
  renderRows(payload.records || []);
}

function renderRows(records) {
  ui.recordsTable.replaceChildren();
  if (records.length === 0) {
    const row = document.createElement("tr");
    row.innerHTML = `<td colspan="5" class="empty">No records found for this booth.</td>`;
    ui.recordsTable.append(row);
    return;
  }

  for (const record of records) {
    const row = document.createElement("tr");
    row.append(
      cell(record.voterId),
      cell(record.epicNumber),
      cell(record.fullName),
      cell(record.relativeName || ""),
      flagCell(record)
    );
    ui.recordsTable.append(row);
  }
}

function flagCell(record) {
  const td = document.createElement("td");
  const list = document.createElement("div");
  list.className = "flag-list";
  if (record.confirmedDuplicates) list.append(flag("Duplicate", "deletion"));
  if (record.suspectedDeceased) list.append(flag("Deceased", "neutral"));
  if (record.highRiskModifications) list.append(flag("Modified", "modification"));
  if (list.children.length === 0) list.textContent = "Clear";
  td.append(list);
  return td;
}

function flag(text, kind) {
  const span = document.createElement("span");
  span.className = `flag ${kind}`;
  span.textContent = text;
  return span;
}

function cell(value) {
  const td = document.createElement("td");
  td.textContent = value ?? "";
  return td;
}

function percent(value, total) {
  return `${Math.round(((value || 0) / total) * 100)}%`;
}

function setBusy(busy, label = "Ready") {
  ui.uploadForm.querySelector("button").disabled = busy;
  ui.compareForm.querySelector("button").disabled = busy;
  ui.refreshDashboard.disabled = busy;
  if (busy) setStatus(label);
}

function setStatus(text) {
  ui.connectionState.textContent = text;
}

function assertOk(response) {
  if (!response.ok) {
    throw new Error(`Request failed ${response.status}`);
  }
}
